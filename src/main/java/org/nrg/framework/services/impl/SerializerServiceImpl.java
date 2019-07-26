/*
 * framework: org.nrg.framework.services.SerializerService
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.framework.services.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.tools.ant.filters.StringInputStream;
import org.nrg.framework.services.SerializerService;
import org.nrg.framework.services.YamlObjectMapper;
import org.nrg.framework.utilities.BasicXnatResourceLocator;
import org.nrg.framework.utilities.ImmutableProperties;
import org.nrg.framework.utilities.PropertiesUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

import javax.xml.parsers.*;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.util.Map;
import java.util.Properties;

@SuppressWarnings("unused")
@Service
@Slf4j
@Getter
@Accessors(prefix = "_")
public class SerializerServiceImpl implements SerializerService {
    @Autowired
    public SerializerServiceImpl(final Jackson2ObjectMapperBuilder builder, final DocumentBuilderFactory documentBuilderFactory, final SAXParserFactory saxParserFactory, final TransformerFactory transformerFactory) throws ParserConfigurationException, SAXNotRecognizedException, SAXNotSupportedException {
        _objectMapper = builder.build();
        _yamlObjectMapper = new YamlObjectMapper();
        _documentBuilderFactory = documentBuilderFactory;
        _saxParserFactory = saxParserFactory;
        _transformerFactory = transformerFactory;

        _documentBuilder = _documentBuilderFactory.newDocumentBuilder();

        _validatingSaxParserFactory = SAXParserFactory.newInstance();
        _validatingSaxParserFactory.setNamespaceAware(true);
        _validatingSaxParserFactory.setValidating(true);
        _validatingSaxParserFactory.setFeature("http://apache.org/xml/features/validation/schema", true);
    }

    @Override
    public JsonNode deserializeJson(final String json) throws IOException {
        return _objectMapper.readTree(json);
    }

    @Override
    public <T> T deserializeJson(final String json, final Class<T> clazz) throws IOException {
        return _objectMapper.readValue(json, clazz);
    }

    @Override
    public <T> T deserializeJson(final String json, final TypeReference<T> typeRef) throws IOException {
        return _objectMapper.readValue(json, typeRef);
    }

    @Override
    public <T> T deserializeJson(final String json, final JavaType type) throws IOException {
        return _objectMapper.readValue(json, type);
    }

    @Override
    public JsonNode deserializeJson(final InputStream input) throws IOException {
        return _objectMapper.readTree(input);
    }

    @Override
    public Map<String, String> deserializeJsonToMapOfStrings(final String json) throws IOException {
        return _objectMapper.readValue(json, TYPE_REF_MAP_STRING_STRING);
    }

    @Override
    public <T> String toJson(final T instance) throws IOException {
        return _objectMapper.writeValueAsString(instance);
    }

    @Override
    public JsonNode deserializeYaml(final String yaml) throws IOException {
        return _yamlObjectMapper.readTree(yaml);
    }

    @Override
    public <T> T deserializeYaml(final String yaml, Class<T> clazz) throws IOException {
        return _yamlObjectMapper.readValue(yaml, clazz);
    }

    @Override
    public <T> T deserializeYaml(final String yaml, final TypeReference<T> typeRef) throws IOException {
        return _yamlObjectMapper.readValue(yaml, typeRef);
    }

    @Override
    public <T> T deserializeYaml(final String json, final JavaType type) throws IOException {
        return _yamlObjectMapper.readValue(json, type);
    }

    @Override
    public JsonNode deserializeYaml(final InputStream input) throws IOException {
        return _yamlObjectMapper.readTree(input);
    }

    @Override
    public <T> T deserializeYaml(final InputStream input, final TypeReference<T> typeRef) throws IOException {
        return _yamlObjectMapper.readValue(input, typeRef);
    }

    @Override
    public <T> String toYaml(final T instance) throws IOException {
        return _yamlObjectMapper.writeValueAsString(instance);
    }

    @Override
    public String toXml(final Document document) throws TransformerException {
        final StringWriter writer = new StringWriter();
        toXml(document, writer, ImmutableProperties.emptyProperties());
        return writer.getBuffer().toString();
    }

    @Override
    public void toXml(final Document document, final Writer writer) throws TransformerException {
        toXml(document, writer, ImmutableProperties.emptyProperties());
    }

    @Override
    public String toXml(final Document document, final Properties properties) throws TransformerException {
        final StringWriter writer = new StringWriter();
        toXml(document, writer, properties);
        return writer.getBuffer().toString();
    }

    @Override
    public void toXml(final Document document, final Writer writer, final Properties properties) throws TransformerException {
        final Transformer transformer = _transformerFactory.newTransformer();
        transformer.setOutputProperties(PropertiesUtils.combine(properties, DEFAULT_XML_TRANSFORM_PROPERTIES));
        transformer.transform(new DOMSource(document), new StreamResult(writer));
    }

    @Override
    public DocumentBuilder getDocumentBuilder() throws ParserConfigurationException {
        return _documentBuilderFactory.newDocumentBuilder();
    }

    @Override
    public SAXParser getSAXParser() throws ParserConfigurationException, SAXException {
        return _saxParserFactory.newSAXParser();
    }

    @Override
    public Document parse(final Resource resource) throws IOException, SAXException {
        return parse(BasicXnatResourceLocator.asString(resource));
    }

    @Override
    public Document parse(final String text) throws IOException, SAXException {
        return parse(new StringInputStream(text));
    }

    @Override
    public Document parse(final InputStream input) throws IOException, SAXException {
        return _documentBuilder.parse(input);
    }

    @Override
    public ValidationHandler validateSchema(final String documentUrl, final String schemaLocations) throws Exception {
        return validate(new InputSource(documentUrl), schemaLocations);
    }

    @Override
    public ValidationHandler validateReader(final Reader reader, final String schemaLocations) throws Exception {
        return validate(new InputSource(reader), schemaLocations);
    }

    @Override
    public ValidationHandler validateInputStream(final InputStream inputStream, final String schemaLocations) throws Exception {
        return validate(new InputSource(inputStream), schemaLocations);
    }

    @Override
    public ValidationHandler validateString(final String xml, final String schemaLocations) throws Exception {
        return validate(new InputSource(new StringReader(xml)), schemaLocations);
    }

    @Override
    public ValidationHandler validate(final InputSource inputSource, final String schemaLocations) throws Exception {
        final SAXParser parser = _validatingSaxParserFactory.newSAXParser();
        if (StringUtils.isNotBlank(schemaLocations)) {
            parser.setProperty("http://apache.org/xml/properties/schema/external-schemaLocation", schemaLocations);
        }
        final ValidationHandler validator = new ValidationHandler();
        parser.parse(inputSource, validator);
        return validator;
    }


    public TypeFactory getTypeFactory() {
        return _objectMapper.getTypeFactory();
    }

    private final ObjectMapper           _objectMapper;
    private final YamlObjectMapper       _yamlObjectMapper;
    private final DocumentBuilderFactory _documentBuilderFactory;
    private final SAXParserFactory       _saxParserFactory;
    private final SAXParserFactory       _validatingSaxParserFactory;
    private final TransformerFactory     _transformerFactory;
    private final DocumentBuilder        _documentBuilder;
}
