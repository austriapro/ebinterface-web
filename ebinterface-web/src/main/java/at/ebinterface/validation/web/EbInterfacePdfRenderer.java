package at.ebinterface.validation.web;

import java.util.Locale;

import org.apache.wicket.Application;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import com.helger.annotation.concurrent.Immutable;
import com.helger.diagnostics.error.IError;
import com.helger.ebinterface.EbInterface61Marshaller;
import com.helger.ebinterface.upgrade.EbInterfaceUpgradeResult;
import com.helger.ebinterface.upgrade.EbInterfaceUpgrader;
import com.helger.xml.serialize.read.DOMReader;

import at.austriapro.rendering.BaseRenderer;
import net.sf.jasperreports.engine.JasperReport;

/**
 * Renders an ebInterface document of any version as PDF. The document is upgraded to ebInterface
 * 6.1 first and rendered with the report tailored to 6.1. If the upgrade fails, the original
 * document is rendered with the generic report that handles all versions.
 */
@Immutable
public final class EbInterfacePdfRenderer
{
  private static final Logger LOGGER = LoggerFactory.getLogger (EbInterfacePdfRenderer.class);

  private EbInterfacePdfRenderer ()
  {}

  /**
   * Upgrade the passed document to ebInterface 6.1.
   *
   * @param aXML
   *        The ebInterface document of any version. May not be <code>null</code>.
   * @return The ebInterface 6.1 document or <code>null</code> if the upgrade failed.
   */
  public static byte @Nullable [] upgradeEbiTo61 (final byte @NonNull [] aXML)
  {
    // Read as XML
    final Document aDoc = DOMReader.readXMLDOM (aXML);
    if (aDoc == null)
    {
      LOGGER.info ("The ebInterface document is not well-formed XML and cannot be upgraded");
      return null;
    }

    // Convert to latest ebi version
    final EbInterfaceUpgradeResult aResult = new EbInterfaceUpgrader ().upgradeToLatest (aDoc);
    for (final IError aError : aResult.getErrorList ())
      LOGGER.info ("ebInterface upgrade from " +
                   aResult.getSourceVersion () +
                   ": " +
                   aError.getAsString (Locale.ENGLISH));

    if (!aResult.isSuccess ())
    {
      LOGGER.info ("The ebInterface document of version " +
                   aResult.getSourceVersion () +
                   " could not be upgraded to 6.1");
      return null;
    }

    // And we're good
    return new EbInterface61Marshaller ().getAsBytes (aResult.getInvoice ());
  }

  /**
   * Render the passed ebInterface document as PDF with the passed reports.
   *
   * @param aGenericReport
   *        The generic report for all ebInterface versions. May not be <code>null</code>.
   * @param aReport61
   *        The report tailored to ebInterface 6.1. May not be <code>null</code>.
   * @param aXML
   *        The ebInterface document of any version. May not be <code>null</code>.
   * @return The PDF bytes.
   * @throws Exception
   *         If rendering fails
   */
  public static byte @NonNull [] renderPdf (@NonNull final JasperReport aGenericReport,
                                            @NonNull final JasperReport aReport61,
                                            final byte @NonNull [] aXML) throws Exception
  {
    final BaseRenderer aRenderer = new BaseRenderer ();
    final byte [] aXML61 = upgradeEbiTo61 (aXML);
    if (aXML61 != null)
    {
      LOGGER.debug ("Rendering PDF from the ebInterface document upgraded to 6.1");
      return aRenderer.renderReport (aReport61, aXML61, null);
    }

    // The document cannot be upgraded (e.g. schema-invalid or older than 3.0)
    LOGGER.debug ("Rendering PDF from the original ebInterface document with the generic report");
    return aRenderer.renderReport (aGenericReport, aXML, null);
  }

  /**
   * Render the passed ebInterface document as PDF with the reports compiled at application start.
   *
   * @param aXML
   *        The ebInterface document of any version. May not be <code>null</code>.
   * @return The PDF bytes.
   * @throws Exception
   *         If rendering fails
   */
  public static byte @NonNull [] renderPdf (final byte @NonNull [] aXML) throws Exception
  {
    final Application aApp = Application.get ();
    return renderPdf (aApp.getMetaData (Constants.METADATAKEY_EBINTERFACE_JRTEMPLATE),
                      aApp.getMetaData (Constants.METADATAKEY_EBINTERFACE_61_JRTEMPLATE),
                      aXML);
  }
}
