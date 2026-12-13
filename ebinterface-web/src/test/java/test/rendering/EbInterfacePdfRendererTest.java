package test.rendering;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import com.helger.xml.serialize.read.DOMReader;

import at.ebinterface.validation.web.EbInterfacePdfRenderer;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

/**
 * Renders all ebInterface test documents as PDF, upgraded to ebInterface 6.1 where possible.
 */
public final class EbInterfacePdfRendererTest
{
  private static final Logger LOGGER = LoggerFactory.getLogger (EbInterfacePdfRendererTest.class);
  private static final Path TARGET_DIR = Paths.get ("target", "pdf-rendering");

  private static JasperReport _compile (final String sPath) throws Exception
  {
    try (final InputStream aIS = EbInterfacePdfRendererTest.class.getClassLoader ().getResourceAsStream (sPath))
    {
      assertNotNull (sPath, aIS);
      return JasperCompileManager.compileReport (JRXmlLoader.load (aIS));
    }
  }

  @Test
  public void testRenderAll () throws Exception
  {
    final JasperReport aGenericReport = _compile ("reports/ebInterface.jrxml");
    final JasperReport aReport61 = _compile ("reports/ebInterface_6p1.jrxml");
    Files.createDirectories (TARGET_DIR);

    final List <Path> aFiles = new ArrayList <> ();
    for (final String sDir : new String [] { "ebinterface", "input-ebinterface-forum" })
      try (final Stream <Path> aStream = Files.walk (Paths.get ("src", "test", "resources", sDir)))
      {
        aStream.filter (x -> x.toString ().endsWith (".xml")).sorted ().forEach (aFiles::add);
      }

    int nUpgraded = 0;
    int nRendered = 0;
    for (final Path aFile : aFiles)
    {
      final byte [] aXML = Files.readAllBytes (aFile);
      final Document aDoc = DOMReader.readXMLDOM (aXML);
      if (aDoc == null)
      {
        LOGGER.info ("Skipping " + aFile + " because it is not well-formed XML");
        continue;
      }
      final boolean bUpgraded = EbInterfacePdfRenderer.upgradeEbiTo61 (aXML) != null;
      if (bUpgraded)
        nUpgraded++;

      final byte [] aPdf = EbInterfacePdfRenderer.renderPdf (aGenericReport, aReport61, aXML);
      assertNotNull (aFile.toString (), aPdf);
      assertTrue (aFile.toString (), new String (aPdf, 0, 4, StandardCharsets.ISO_8859_1).equals ("%PDF"));
      nRendered++;

      final String sName = aFile.toString ().replace ('/', '_').replace ('\\', '_').replace (".xml", ".pdf");
      Files.write (TARGET_DIR.resolve ((bUpgraded ? "6p1_" : "generic_") + sName), aPdf);
      LOGGER.info ((bUpgraded ? "Upgraded to 6.1: " : "Generic report: ") + aFile);
    }
    LOGGER.info ("Rendered " + nRendered + " documents, " + nUpgraded + " of them upgraded to ebInterface 6.1");
    assertTrue (nUpgraded > 0);
  }
}
