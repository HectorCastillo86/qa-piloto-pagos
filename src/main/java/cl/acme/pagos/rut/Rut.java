package cl.acme.pagos.rut;

/** Validación y normalización de RUT chileno (dígito verificador módulo 11). */
public final class Rut {

    private static final int MAX_DIGITOS = 8;

    private Rut() {
    }

    /**
     * Normaliza un RUT a la forma {@code 12345678-5}: sin puntos, con guion y DV en mayúscula.
     *
     * @throws IllegalArgumentException si el formato o el dígito verificador son inválidos
     */
    public static String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio");
        }
        String limpio = valor.replace(".", "").replace(" ", "").toUpperCase();
        int guion = limpio.lastIndexOf('-');
        String cuerpo;
        char dv;
        if (guion >= 0) {
            if (guion != limpio.length() - 2) {
                throw new IllegalArgumentException("RUT con formato inválido: " + valor);
            }
            cuerpo = limpio.substring(0, guion);
            dv = limpio.charAt(guion + 1);
        } else {
            if (limpio.length() < 2) {
                throw new IllegalArgumentException("RUT con formato inválido: " + valor);
            }
            cuerpo = limpio.substring(0, limpio.length() - 1);
            dv = limpio.charAt(limpio.length() - 1);
        }
        cuerpo = cuerpo.replaceFirst("^0+(?=\\d)", "");
        if (cuerpo.isEmpty() || cuerpo.length() > MAX_DIGITOS || !cuerpo.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("RUT con formato inválido: " + valor);
        }
        int numero = Integer.parseInt(cuerpo);
        if (numero == 0) {
            throw new IllegalArgumentException("RUT con formato inválido: " + valor);
        }
        if (calcularDv(numero) != dv) {
            throw new IllegalArgumentException("Dígito verificador incorrecto: " + valor);
        }
        return numero + "-" + dv;
    }

    /** Indica si el valor es un RUT válido. */
    public static boolean esValido(String valor) {
        try {
            normalizar(valor);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Dígito verificador del cuerpo numérico: '0'-'9' o 'K'. */
    public static char calcularDv(int cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int n = cuerpo; n > 0; n /= 10) {
            suma += (n % 10) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }
}
