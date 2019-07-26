package org.nrg.framework.configuration;

import org.nrg.framework.exceptions.NrgServiceException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;

@Configuration
public class XmlHandlerFactoryConfig {
    @Bean
    public DocumentBuilderFactory createDocumentBuilderFactory() throws NrgServiceException {
        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setExpandEntityReferences(false);
            return factory;
        } catch (ParserConfigurationException e) {
            throw new NrgServiceException("Failed to set 'Secure Processing' feature on DocumentBuilderFactory implementation of type " + factory.getClass(), e);
        }
    }

    @Bean
    public SAXParserFactory createSAXParserFactory() throws NrgServiceException {
        final SAXParserFactory factory = SAXParserFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            return factory;
        } catch (SAXNotRecognizedException | ParserConfigurationException | SAXNotSupportedException e) {
            throw new NrgServiceException("Failed to set 'Secure Processing' feature on SAXParserFactory implementation of type " + factory.getClass(), e);
        }
    }

    @Bean
    public TransformerFactory transformerFactory() throws NrgServiceException {
        final TransformerFactory factory = TransformerFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            return factory;
        } catch (TransformerConfigurationException e) {
            throw new NrgServiceException("Failed to set 'Secure Processing' feature on TransformerFactory implementation of type " + factory.getClass(), e);
        }
    }
}
