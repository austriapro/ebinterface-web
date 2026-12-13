/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2026 AUSTRIAPRO
 */
package at.ebinterface.validation.validator;

import java.io.IOException;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.apache.commons.xml.secure.SecureSchemaFactory;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import com.helger.base.io.nonblocking.NonBlockingStringWriter;
import com.helger.ebinterface.CEbInterface;
import com.helger.ebinterface.EEbInterfaceVersion;
import com.helger.ebinterface.visualization.VisualizationManager;
import com.helger.io.resource.ClassPathResource;
import com.helger.xml.ls.SimpleLSResourceResolver;
import com.helger.xml.sax.InputSourceFactory;
import com.helger.xml.serialize.read.DOMReader;
import com.helger.xml.serialize.write.EXMLCharMode;
import com.helger.xml.serialize.write.EXMLIncorrectCharacterHandling;
import com.helger.xml.serialize.write.EXMLSerializeVersion;
import com.helger.xml.serialize.write.XMLMaskHelper;
import com.helger.xml.transform.TransformResultFactory;
import com.helger.xml.transform.TransformSourceFactory;

import at.ebinterface.validation.exception.NamespaceUnknownException;
import at.ebinterface.validation.parser.CustomParser;
import at.ebinterface.validation.parser.EbiVersion;
import at.ebinterface.validation.rtr.VerificationServiceInvoker;
import at.ebinterface.validation.rtr.generated.VerifyDocumentRequest;
import at.ebinterface.validation.rtr.generated.VerifyDocumentResponse;

/**
 * This class validates a given ebInterface XML instance against a schematron
 * file (already transformed to .xsl)
 *
 * @author pl
 */
public class EbInterfaceValidator
{
  private static final Logger LOGGER = LoggerFactory.getLogger (EbInterfaceValidator.class);

  /**
   * Schemas for checking XML instances against the ebInterface schemas. Schemas are thread-safe,
   * validators are not - so a new validator is created for every validation.
   */
  private static final Schema SCHEMA_30;
  private static final Schema SCHEMA_302;
  private static final Schema SCHEMA_40;
  private static final Schema SCHEMA_41;
  private static final Schema SCHEMA_42;
  private static final Schema SCHEMA_43;
  private static final Schema SCHEMA_50;
  private static final Schema SCHEMA_60;
  private static final Schema SCHEMA_61;

  @NonNull
  private static Source [] _map (@NonNull final List <ClassPathResource> xsds)
  {
    final int nLen = xsds.size ();
    final Source [] ret = new Source [nLen];
    for (int i = 0; i < nLen; ++i)
      ret[i] = TransformSourceFactory.create (xsds.get (i));
    return ret;
  }

  /**
   * Initialize the validator
   */
  static
  {
    LOGGER.info ("Start initializing ebInterface XML Schemas");

    // The secure factory also secures the validators created from the schemas
    final SchemaFactory factory = SecureSchemaFactory.newInstance (XMLConstants.W3C_XML_SCHEMA_NS_URI);
    // The ebInterface schemas reference each other within the classpath - only these local resources
    // may be resolved, remote ones stay blocked
    factory.setResourceResolver (new SimpleLSResourceResolver ());

    try
    {
      SCHEMA_30 = factory.newSchema (_map (CEbInterface.EBINTERFACE_30_XSDS));
      SCHEMA_302 = factory.newSchema (_map (CEbInterface.EBINTERFACE_302_XSDS));
      SCHEMA_40 = factory.newSchema (_map (CEbInterface.EBINTERFACE_40_XSDS));
      SCHEMA_41 = factory.newSchema (_map (CEbInterface.EBINTERFACE_41_XSDS));
      SCHEMA_42 = factory.newSchema (_map (CEbInterface.EBINTERFACE_42_XSDS));
      SCHEMA_43 = factory.newSchema (_map (CEbInterface.EBINTERFACE_43_XSDS));
      SCHEMA_50 = factory.newSchema (_map (CEbInterface.EBINTERFACE_50_XSDS));
      SCHEMA_60 = factory.newSchema (_map (CEbInterface.EBINTERFACE_60_XSDS));
      SCHEMA_61 = factory.newSchema (_map (CEbInterface.EBINTERFACE_61_XSDS));
    }
    catch (final Exception e)
    {
      throw new RuntimeException (e);
    }

    LOGGER.info ("Finished initializing ebInterface stuff");
  }

  /**
   * Validate the XML instance input stream
   *
   * @param uploadedData
   *        The XML data
   * @return The validation result. Never <code>null</code>.
   */
  public ValidationResult validateXMLInstanceAgainstSchema (final byte [] uploadedData)
  {
    LOGGER.info ("Performing XML validation");
    final ValidationResult result = new ValidationResult ();

    // Step 0 - read XML
    final Document aDoc = DOMReader.readXMLDOM (uploadedData);
    if (aDoc == null)
    {
      result.setSchemaValidationErrorMessage ("Die hochgeladene Datei konnte nicht als XML interpretiert werden.");
      return result;
    }

    // Step 1 - determine the correct ebInterface version
    final EbiVersion version;
    try
    {
      version = CustomParser.INSTANCE.getEbInterfaceDetails (aDoc);
      result.setDeterminedEbInterfaceVersion (version);
    }
    catch (final NamespaceUnknownException ex)
    {
      result.setSchemaValidationErrorMessage (ex.getMessage ());
      return result;
    }

    LOGGER.info ("XML determined as " + version.getCaption ());

    // Step 2 - invoke the correct parser for the determined ebInterface
    // version
    try
    {
      final SAXSource saxSource = new SAXSource (InputSourceFactory.create (uploadedData));

      final EEbInterfaceVersion v = version.getVersion ();
      switch (v)
      {
        case V30:
          SCHEMA_30.newValidator ().validate (saxSource);
          break;
        case V302:
          SCHEMA_302.newValidator ().validate (saxSource);
          break;
        case V40:
          SCHEMA_40.newValidator ().validate (saxSource);
          break;
        case V41:
          SCHEMA_41.newValidator ().validate (saxSource);
          break;
        case V42:
          SCHEMA_42.newValidator ().validate (saxSource);
          break;
        case V43:
          SCHEMA_43.newValidator ().validate (saxSource);
          break;
        case V50:
          SCHEMA_50.newValidator ().validate (saxSource);
          break;
        case V60:
          SCHEMA_60.newValidator ().validate (saxSource);
          break;
        case V61:
          SCHEMA_61.newValidator ().validate (saxSource);
          break;
        default:
          throw new IllegalStateException ("Unsupported version " + v);
      }
    }
    catch (final SAXException e)
    {
      result.setSchemaValidationErrorMessage (e.getMessage ());
    }
    catch (final IOException e)
    {
      throw new RuntimeException (e);
    }

    // Step 3 - in case the document is signed, check the signature as well
    if (version.isSigned ())
    {
      if (VerificationServiceInvoker.isActivated ())
      {
        LOGGER.info ("XML document is signed and the VerificationService is active");

        // Build the request for the verification Web Service
        // Create a verification request
        final VerifyDocumentRequest request = new VerifyDocumentRequest ();

        // Set the document
        request.setDocument (uploadedData);
        // No PDF report required
        request.setRequestPDFReport (Boolean.FALSE);
        // Expect German results
        request.setLanguage ("de");

        try
        {
          final VerifyDocumentResponse response = VerificationServiceInvoker.verifyDocument (request);
          result.setVerifyDocumentResponse (response);
        }
        catch (final Exception e)
        {
          LOGGER.warn ("Error in signature validation: " + e.getMessage ());
          result.setSignatureValidationExceptionMessage (e.getMessage ());
        }
      }
      else
      {
        LOGGER.info ("XML document is signed but the VerificationService is disabled");
      }
    }

    return result;
  }

  /**
   * Apply the correct stylesheet and transform the input
   *
   * @return the string representation
   */
  public String transformInput (final byte [] uploadedData, final EEbInterfaceVersion version)
  {
    LOGGER.info ("Creating HTML output for ebInterface " + version.getVersion ());

    try
    {
      final Document aDoc = DOMReader.readXMLDOM (uploadedData);
      if (aDoc == null)
        return "XSLT Transformation konnte nicht ausgeführt werden. Fehler: die hochgeladene Datei konnte nicht als XML interpretiert werden.";

      try (final NonBlockingStringWriter sw = new NonBlockingStringWriter ())
      {
        VisualizationManager.visualize (version, new DOMSource (aDoc), TransformResultFactory.create (sw));
        return sw.getAsString ();
      }
    }
    catch (final Exception e)
    {
      // The result is shown as HTML - the message may contain parts of the document
      return "XSLT Transformation konnte nicht ausgeführt werden. Fehler: " +
             new String (XMLMaskHelper.getMaskedXMLText (EXMLSerializeVersion.HTML,
                                                         EXMLCharMode.TEXT,
                                                         EXMLIncorrectCharacterHandling.DO_NOT_WRITE_NO_LOG,
                                                         String.valueOf (e.getMessage ())));
    }
  }
}
