package at.ebinterface.validation.web;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.apache.wicket.Page;
import org.apache.wicket.RuntimeConfigurationType;
import org.apache.wicket.core.request.handler.RenderPageRequestHandler;
import org.apache.wicket.csp.CSPDirective;
import org.apache.wicket.protocol.http.WebApplication;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.base.exception.InitializationException;
import com.helger.base.string.StringHelper;

import at.ebinterface.validation.validator.EbInterfaceValidator;
import at.ebinterface.validation.web.pages.BasePage;
import at.ebinterface.validation.web.pages.LabsPage;
import at.ebinterface.validation.web.pages.PrintViewPage;
import at.ebinterface.validation.web.pages.ServicePage;
import at.ebinterface.validation.web.pages.StartPage;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

/**
 * The application class for the ebInterface validation application
 *
 * @author pl
 */
public class ValidationApplication extends WebApplication
{

  /**
   * Defines whether the application shall be started in develop or deployment mode
   */
  private static RuntimeConfigurationType CONFIGURATION_TYPE = RuntimeConfigurationType.DEPLOYMENT;

  private static final Logger LOG = LoggerFactory.getLogger (ValidationApplication.class.getName ());

  private static final String APP_PATH;

  /**
   * The favicon used in BasePage.html.
   */
  private static final String FAVICON_URL = "https://www.wko.at/favicon.ico";

  static
  {
    // Set the manual keystore, otherwise the RTR certificate is not trusted
    try
    {
      final URL url = ValidationApplication.class.getResource ("/keystore.jks");
      LOG.info ("Setting key store reference to {}", url.getPath ());
      System.setProperty ("javax.net.ssl.trustStore", url.getPath ());
      System.setProperty ("javax.net.ssl.trustStorePassword", "");

    }
    catch (final Exception e1)
    {
      throw new RuntimeException ("Error while reading SSL Keystore. Unable to proceed.", e1);
    }

    APP_PATH = System.getenv ("APPLICATION_PATH");
    if (StringHelper.isEmpty (APP_PATH))
      LOG.debug ("APPLICATION_PATH not set, always returning default homepage");
  }

  /**
   * Load and compile a JasperReports template from the class path.
   *
   * @param sPath
   *        The class path of the JRXML file. May not be <code>null</code>.
   * @return The compiled report. Never <code>null</code>.
   * @throws InitializationException
   *         If the template cannot be loaded or compiled
   */
  @NonNull
  private static JasperReport _compileReport (@NonNull final String sPath)
  {
    LOG.info ("Compiling JasperReport template '" + sPath + "'");
    try (final InputStream aIS = ValidationApplication.class.getClassLoader ().getResourceAsStream (sPath))
    {
      if (aIS == null)
        throw new InitializationException ("The JasperReport template '" + sPath + "' was not found");
      final JasperDesign aDesign = JRXmlLoader.load (aIS);
      final JasperReport ret = JasperCompileManager.compileReport (aDesign);
      LOG.info ("JasperReport template '" + sPath + "' was compiled successfully");
      return ret;
    }
    catch (final InitializationException ex)
    {
      throw ex;
    }
    catch (final Exception ex)
    {
      throw new InitializationException ("Failed to compile the JasperReport template '" + sPath + "'", ex);
    }
  }

  @SuppressWarnings ("removal")
  @Override
  protected void init ()
  {
    super.init ();

    // Wicket uses a strict Content Security Policy by default, that only allows scripts and
    // stylesheets with a nonce and fonts and images from this application. The external scripts
    // and stylesheets of BasePage get the nonce from Wicket, but the web fonts referenced by the
    // Font Awesome stylesheet and the favicon must be allowed explicitly.
    getCspSettings ().blocking ()
                     .add (CSPDirective.FONT_SRC, BasePage.FONTAWESOME_CDN_PATH)
                     .add (CSPDirective.IMG_SRC, FAVICON_URL);

    // The print view shows the HTML created by the ebInterface visualisation XSLTs, which use
    // inline styles and other external resources and contain no scripts of this application.
    // Therefore it is excluded from the Content Security Policy. The filter is otherwise identical
    // to the Wicket default.
    getCspSettings ().setProtectedFilter (aHandler -> aHandler instanceof final RenderPageRequestHandler aPageHandler &&
                                                      !PrintViewPage.class.equals (aPageHandler.getPageClass ()));

    // The application cannot render PDFs without the reports, so it must not start without them
    setMetaData (Constants.METADATAKEY_EBINTERFACE_JRTEMPLATE, _compileReport ("reports/ebInterface.jrxml"));
    setMetaData (Constants.METADATAKEY_EBINTERFACE_61_JRTEMPLATE, _compileReport ("reports/ebInterface_6p1.jrxml"));

    LOG.info ("Initializing XML schema validator for ebInterface");
    final EbInterfaceValidator validator = new EbInterfaceValidator ();
    setMetaData (Constants.METADATAKEY_EBINTERFACE_XMLSCHEMAVALIDATOR, validator);
    LOG.info ("XML schema validator for ebInterface is now stored in application context.");

    getMarkupSettings ().setDefaultMarkupEncoding (StandardCharsets.UTF_8.name ());
    getRequestCycleSettings ().setResponseRequestEncoding (StandardCharsets.UTF_8.name ());

    mountPage ("/service", ServicePage.class);
    mountPage ("/labs", LabsPage.class);
  }

  /**
   * Returns the configuration type (develop or deployment)
   */
  @Override
  public RuntimeConfigurationType getConfigurationType ()
  {
    return CONFIGURATION_TYPE;
  }

  /**
   * Returns the home page
   */
  @Override
  public Class <? extends Page> getHomePage ()
  {
    // https://gitlab.ecosio.com/misc/austriapro/issues/11
    Class <? extends Page> homePage = StartPage.class;

    if (StringHelper.isNotEmpty (APP_PATH))
      switch (APP_PATH)
      {
        case "service" ->
        {
          LOG.debug ("Homepage is ServicePage");
          homePage = ServicePage.class;
        }
        case "labs" ->
        {
          LOG.debug ("Homepage is LabsPage");
          homePage = LabsPage.class;
        }
        default -> LOG.info ("Could not determine type of landing page, using startpage");
      }
    return homePage;
  }
}
