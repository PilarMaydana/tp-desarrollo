package capitalhumano.features.candidato.model;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Enumeración que representa los países de Latinoamérica admitidos como nacionalidad para los candidatos.
 * Reconoce únicamente nombres de países (sin gentilicios), sin distinguir entre mayúsculas, minúsculas o tildes.
 */
public enum Nacionalidad {

    ARGENTINA("Argentina", "argentina"),
    BOLIVIA("Bolivia", "bolivia"),
    BRASIL("Brasil", "brasil", "brazil"),
    CHILE("Chile", "chile"),
    COLOMBIA("Colombia", "colombia"),
    COSTA_RICA("Costa Rica", "costa rica"),
    CUBA("Cuba", "cuba"),
    ECUADOR("Ecuador", "ecuador"),
    EL_SALVADOR("El Salvador", "el salvador"),
    GUATEMALA("Guatemala", "guatemala"),
    HONDURAS("Honduras", "honduras"),
    MEXICO("México", "mexico", "méxico"),
    NICARAGUA("Nicaragua", "nicaragua"),
    PANAMA("Panamá", "panama", "panamá"),
    PARAGUAY("Paraguay", "paraguay"),
    PERU("Perú", "peru", "perú"),
    PUERTO_RICO("Puerto Rico", "puerto rico"),
    REPUBLICA_DOMINICANA("República Dominicana", "republica dominicana", "república dominicana"),
    URUGUAY("Uruguay", "uruguay"),
    VENEZUELA("Venezuela", "venezuela");

    private final String nombrePais;
    private final Set<String> aliasNormalizados;

    Nacionalidad(String nombrePais, String... alias) {
        this.nombrePais = nombrePais;
        Set<String> set = new HashSet<>();
        set.add(normalizarCadena(nombrePais));
        set.add(normalizarCadena(name()));
        for (String a : alias) {
            set.add(normalizarCadena(a));
        }
        this.aliasNormalizados = Collections.unmodifiableSet(set);
    }

    public String getNombrePais() {
        return nombrePais;
    }

    public Set<String> getAliasNormalizados() {
        return aliasNormalizados;
    }

    /**
     * Parsea una cadena de texto y retorna la Nacionalidad correspondiente si coincide
     * con alguno de los nombres de países latinoamericanos admitidos (sin gentilicios).
     *
     * @param raw texto ingresado
     * @return Optional con la Nacionalidad encontrada o empty si no es válida
     */
    public static Optional<Nacionalidad> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        String normalizado = normalizarCadena(raw);

        for (Nacionalidad n : values()) {
            if (n.aliasNormalizados.contains(normalizado)) {
                return Optional.of(n);
            }
        }

        return Optional.empty();
    }

    /**
     * Quita acentos, signos diacríticos, espacios redundantes y pasa a minúsculas.
     */
    private static String normalizarCadena(String input) {
        if (input == null) return "";
        String base = Normalizer.normalize(input.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return base.replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
    }
}
