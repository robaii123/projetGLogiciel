package fr.u_paris.gla.project.io;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HoraireGeneratorTest {

    @Test
    public void testGenerateHoraire() throws IOException {
        // Appeler la méthode principale pour générer le fichier
        String inputStopsFilePath = "src/main/resources/data/cleaned_stops.csv";
        String inputTracesFilePath = "src/main/resources/data/cleaned_traces.csv";
        String outputFilePath = "horaire.csv";
        
        // Simuler la génération du fichier (en fait, on appelle le main)
        HoraireGenerator.main(new String[]{inputStopsFilePath, inputTracesFilePath, outputFilePath});
        
        // Vérifier que le fichier horaire.csv est bien généré dans le répertoire Time
        File generatedFile = new File(outputFilePath);
        assertTrue(generatedFile.exists(), "Le fichier horaire.csv devrait exister");
    }
}

