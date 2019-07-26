package org.nrg.framework.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.nrg.framework.services.impl.ValidationHandler;
import org.nrg.framework.utilities.ImmutableProperties;
import org.springframework.core.io.Resource;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public interface SerializerService {
    Properties DEFAULT_XML_TRANSFORM_PROPERTIES = ImmutableProperties.builder().property(OutputKeys.INDENT, "yes").property("{http://xml.apache.org/xslt}indent-amount", "4").build();

    TypeReference<ArrayList<String>>                  TYPE_REF_LIST_STRING            = new TypeReference<ArrayList<String>>() {
    };
    TypeReference<HashMap<String, ArrayList<String>>> TYPE_REF_MAP_STRING_LIST_STRING = new TypeReference<HashMap<String, ArrayList<String>>>() {
    };
    TypeReference<HashMap<String, Double>>            TYPE_REF_MAP_STRING_DOUBLE      = new TypeReference<HashMap<String, Double>>() {
    };
    TypeReference<HashMap<String, String>>            TYPE_REF_MAP_STRING_STRING      = new TypeReference<HashMap<String, String>>() {
    };

    JsonNode deserializeJson(String json) throws IOException;

    <T> T deserializeJson(String json, Class<T> clazz) throws IOException;

    <T> T deserializeJson(String json, TypeReference<T> typeRef) throws IOException;

    <T> T deserializeJson(String json, JavaType type) throws IOException;

    JsonNode deserializeJson(InputStream input) throws IOException;

    Map<String, String> deserializeJsonToMapOfStrings(String json) throws IOException;

    <T> String toJson(T instance) throws IOException;

    JsonNode deserializeYaml(String yaml) throws IOException;

    <T> T deserializeYaml(String yaml, Class<T> clazz) throws IOException;

    <T> T deserializeYaml(String yaml, TypeReference<T> typeRef) throws IOException;

    <T> T deserializeYaml(String json, JavaType type) throws IOException;

    JsonNode deserializeYaml(InputStream input) throws IOException;

    <T> T deserializeYaml(InputStream input, TypeReference<T> typeRef) throws IOException;

    <T> String toYaml(T instance) throws IOException;

    String toXml(Document document) throws TransformerException;

    void toXml(Document document, Writer writer) throws TransformerException;

    String toXml(Document document, Properties properties) throws TransformerException;

    void toXml(Document document, Writer writer, Properties properties) throws TransformerException;

    ObjectMapper getObjectMapper();

    YamlObjectMapper getYamlObjectMapper();

    DocumentBuilder getDocumentBuilder() throws ParserConfigurationException;

    SAXParser getSAXParser() throws ParserConfigurationException, SAXException;

    Document parse(Resource plainXml) throws IOException, SAXException;

    Document parse(String plainXml) throws IOException, SAXException;

    Document parse(InputStream plainXml) throws IOException, SAXException;

    ValidationHandler validateSchema(final String documentUrl, final String schemaLocations) throws Exception;

    ValidationHandler validateReader(final Reader stream, final String schemaLocations) throws Exception;

    ValidationHandler validateInputStream(final InputStream stream, final String schemaLocations) throws Exception;

    ValidationHandler validateString(final String xml, final String schemaLocations) throws Exception;

    ValidationHandler validate(final InputSource inputSource, final String schemaLocations) throws Exception;
}
