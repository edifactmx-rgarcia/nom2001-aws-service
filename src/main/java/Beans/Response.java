package Beans;

import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

/**
 *
 * @author Uxmal
 */
@XmlType(name = "Response")
@Data
public class Response {

    private String codigo;
    private String mensage;
    private String uuid;
    private String pdf;
    private String xml;
}
