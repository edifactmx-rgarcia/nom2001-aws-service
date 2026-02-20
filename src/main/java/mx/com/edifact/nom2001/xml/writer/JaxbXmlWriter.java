package mx.com.edifact.nom2001.xml.writer;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import mx.com.edifact.nom2001.dto.SchemaPair;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import mx.com.edifact.nom2001.xml.util.XmlDocumentFactory;
import mx.gob.sat.cfd._4.Comprobante;
import mx.gob.sat.nomina12.Nomina;
import org.w3c.dom.Document;

/**
 *
 * @author rgarcia
 */
public final class JaxbXmlWriter {

    //private static final ConcurrentMap<Class<?>, JAXBContext> CONTEXT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, SchemaPair> COMPLEMENTO_MAP = new HashMap<>();
    private static final XmlDocumentFactory documentFactory;
    private static final JAXBContext SHARED_CONTEXT;
    private static final TransformerFactory TRANSFORMER_FACTORY = TransformerFactory.newInstance();

    static {
        COMPLEMENTO_MAP.put(Nomina.class, new SchemaPair(
                "http://www.sat.gob.mx/nomina12",
                "http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd"));

        documentFactory = new XmlDocumentFactory();

        try {
            SHARED_CONTEXT = JAXBContext.newInstance(Comprobante.class, Nomina.class);
        } catch (JAXBException e) {
            throw new ExceptionInInitializerError("Error inicializando JAXB: " + e.getMessage());
        }
    }

    private final String encoding;
    private final boolean formatOutput;

    private JaxbXmlWriter(Builder builder) {
        this.encoding = builder.encoding;
        this.formatOutput = builder.formatOutput;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Document convertToDocument(Comprobante comprobante) {
        try {
            Document doc = documentFactory.createEmptyDocument();
            this.write(comprobante, doc);
            return doc;
        } catch (ParserConfigurationException | JAXBException ex) {
            throw new ServiceException(ErrorCode.ERROR_MARSHALLING_XML, ex);
        }
    }

    public String convertToBase64(Document source) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                OutputStream base64Out = Base64.getEncoder().wrap(baos)) {

            Transformer transformer = TRANSFORMER_FACTORY.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "no");
            transformer.transform(new DOMSource(source), new StreamResult(base64Out));
            return baos.toString();
        } catch (Exception ex) {
            throw new ServiceException(ErrorCode.ERROR_CONVERSION_BASE64, ex);
        }
    }

    private void write(Comprobante source, Document target) throws JAXBException, ParserConfigurationException {
        Set<SchemaPair> schemasUnicos = new LinkedHashSet<>();

        if (source.getComplemento() != null) {
            source.getComplemento().getAny().forEach(item -> {
                SchemaPair schema = COMPLEMENTO_MAP.get(item.getClass());
                if (schema != null) {
                    schemasUnicos.add(schema);
                }
            });
        }

        StringBuilder schemaLocationBuilder = new StringBuilder("http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd");
        schemasUnicos.forEach(schema -> {
            schemaLocationBuilder.append(" ").append(schema.getPair());
        });

        Marshaller marshaller = SHARED_CONTEXT.createMarshaller();

        marshaller.setProperty(Marshaller.JAXB_ENCODING, encoding);
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, formatOutput);
        marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, schemaLocationBuilder.toString());

        marshaller.marshal(source, target);
    }

    private static JAXBContext newContext(Class<?> cls) {
        try {
            return JAXBContext.newInstance(cls);
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }
    }

    public static class Builder {

        private String encoding = "UTF-8";
        private boolean formatOutput = false;

        public Builder withEncoding(String encoding) {
            this.encoding = encoding;
            return this;
        }

        public Builder withFormatting(boolean format) {
            this.formatOutput = format;
            return this;
        }

        public JaxbXmlWriter build() {
            return new JaxbXmlWriter(this);
        }
    }

}
