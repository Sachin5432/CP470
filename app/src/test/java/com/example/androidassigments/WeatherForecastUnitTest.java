package com.example.androidassigments;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class WeatherForecastUnitTest {

    @Test
    public void testOpenWeatherMapXmlParsing() throws Exception {
        String xmlData = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<current>" +
                "  <city id=\"6094817\" name=\"Ottawa\">" +
                "    <country>CA</country>" +
                "  </city>" +
                "  <temperature value=\"15.5\" min=\"12.0\" max=\"18.0\" unit=\"celsius\"/>" +
                "  <weather number=\"800\" value=\"clear sky\" icon=\"01d\"/>" +
                "</current>";

        InputStream inputStream = new ByteArrayInputStream(xmlData.getBytes(StandardCharsets.UTF_8));
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(inputStream);
        doc.getDocumentElement().normalize();

        NodeList tempNodes = doc.getElementsByTagName("temperature");
        assertEquals(1, tempNodes.getLength());
        Element tempElement = (Element) tempNodes.item(0);

        String currentTemp = tempElement.getAttribute("value");
        String minTemp = tempElement.getAttribute("min");
        String maxTemp = tempElement.getAttribute("max");

        NodeList weatherNodes = doc.getElementsByTagName("weather");
        assertEquals(1, weatherNodes.getLength());
        Element weatherElement = (Element) weatherNodes.item(0);
        String iconName = weatherElement.getAttribute("icon");

        assertNotNull(currentTemp);
        assertNotNull(minTemp);
        assertNotNull(maxTemp);
        assertNotNull(iconName);

        assertEquals("15.5", currentTemp);
        assertEquals("12.0", minTemp);
        assertEquals("18.0", maxTemp);
        assertEquals("01d", iconName);
    }
}
