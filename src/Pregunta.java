import java.io.File;
import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class Pregunta {
    String enunciado;
    String opcionA;
    String opcionB;
    String opcionC;
    String opcionD;
    String respuestaCorrecta;

    public Pregunta(String enunciado, String opcionA, String opcionB, String opcionC, String opcionD, String respuestaCorrecta) {
        this.enunciado = enunciado;
        this.opcionA = opcionA;
        this.opcionB = opcionB;
        this.opcionC = opcionC;
        this.opcionD = opcionD;
        this.respuestaCorrecta = respuestaCorrecta;
    }

    public static ArrayList<Pregunta> getPreguntas() {
        ArrayList<Pregunta> preguntas = new ArrayList<>();
        
        try {
            // Lectura dinamica desde el archivo XML usando tecnologias DOM clasicas
            File archivoXml = new File("preguntas.xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(archivoXml);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("pregunta");

            for (int temp = 0; temp < nList.getLength(); temp++) {
                Element elemento = (Element) nList.item(temp);

                String enun = elemento.getElementsByTagName("enunciado").item(0).getTextContent();
                String opA = elemento.getElementsByTagName("opA").item(0).getTextContent();
                String opB = elemento.getElementsByTagName("opB").item(0).getTextContent();
                String opC = elemento.getElementsByTagName("opC").item(0).getTextContent();
                String opD = elemento.getElementsByTagName("opD").item(0).getTextContent();
                String correcta = elemento.getElementsByTagName("correcta").item(0).getTextContent();

                preguntas.add(new Pregunta(enun, opA, opB, opC, opD, correcta));
            }

        } catch (Exception e) {
            System.err.println("Error leyendo XML: " + e.getMessage());
        }

        return preguntas;
    }
}
