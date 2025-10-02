package be.smals.nisssync.util;

import org.w3c.dom.Document;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public final class XmlUtil {
    private XmlUtil() {}

    public static Document parse(String xml) throws Exception {
        var dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        dbf.setExpandEntityReferences(false);
        // Harden parser against XXE
        try {
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        } catch (Exception ignored) {
            // Feature may not be supported on all JRE vendors; safe to ignore
        }
        var db = dbf.newDocumentBuilder();
        try (var in = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
            return db.parse(in);
        }
    }

    public static String xpath(Document doc, String expression) throws Exception {
        XPath x = XPathFactory.newInstance().newXPath();
        XPathExpression xp = x.compile(expression);
        Object result = xp.evaluate(doc, XPathConstants.STRING);
        String s = (String) result;
        return (s != null && !s.isBlank()) ? s : null;
    }

    public static String escape(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
                //.replace(""", "&quot;")
                //.replace("'", "&apos;");
    }
}
