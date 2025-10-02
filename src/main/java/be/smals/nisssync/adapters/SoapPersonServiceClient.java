package be.smals.nisssync.adapters;

import be.smals.nisssync.domain.PersonDetails;
import be.smals.nisssync.ports.PersonServiceClient;
import be.smals.nisssync.util.XmlUtil;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class SoapPersonServiceClient implements PersonServiceClient {

    private final HttpClient http;
    private final URI endpoint;
    private final String soapAction; // e.g., "urn:GetPersonByNiss"

    public SoapPersonServiceClient(URI endpoint, String soapAction) {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.endpoint = endpoint;
        this.soapAction = soapAction;
    }

    @Override
    public PersonDetails fetchDetailsByNiss(String niss) throws Exception {
        String body = buildEnvelope(niss);
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", soapAction)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new IllegalStateException("SOAP HTTP " + resp.statusCode() + " — " + resp.body());
        }

        var doc = XmlUtil.parse(resp.body());
        String firstName = XmlUtil.xpath(doc,
                "/*[local-name()='Envelope']/*[local-name()='Body']/*[local-name()='GetPersonByNissResponse']/*[local-name()='Person']/*[local-name()='FirstName']/text()");
        String lastName = XmlUtil.xpath(doc,
                "/*[local-name()='Envelope']/*[local-name()='Body']/*[local-name()='GetPersonByNissResponse']/*[local-name()='Person']/*[local-name()='LastName']/text()");

        if (firstName == null || lastName == null) {
            String faultStr = XmlUtil.xpath(doc,
                    "/*[local-name()='Envelope']/*[local-name()='Body']/*[local-name()='Fault']/*[local-name()='faultstring']/text()");
            throw new IllegalStateException("Missing fields in SOAP response" + (faultStr != null ? " — " + faultStr : ""));
        }

        return new PersonDetails(firstName, lastName);
    }

    private String buildEnvelope(String niss) {
        return """
               <?xml version="1.0" encoding="UTF-8"?>
               <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                 <soap:Body>
                   <GetPersonByNiss xmlns="http://yourns.example/people">
                     <Niss>%s</Niss>
                   </GetPersonByNiss>
                 </soap:Body>
               </soap:Envelope>
               """.formatted(XmlUtil.escape(niss));
    }
}
