/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2026 AUSTRIAPRO
 */
package at.ebinterface.validation.validator;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;

import org.apache.commons.xml.secure.SecureSAXParserFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

/**
 * Factory providing XXE-save SAX-parser
 */
public class SAXParserFactory
{
  private static final Logger LOG = LoggerFactory.getLogger (SAXParserFactory.class);

  /**
   * Creates a new SAXParser instance
   */
  public static SAXParser newInstance ()
  {
    try
    {
      // Never resolves external resources. A new factory is used every time, because the secure
      // factories are not thread-safe.
      // Name clash with this class - therefore the JAXP type is fully qualified
      final javax.xml.parsers.SAXParserFactory aFactory = SecureSAXParserFactory.newInstance ();
      // DOCTYPEs are not needed at all - reject them instead of only neutralising them
      aFactory.setFeature ("http://apache.org/xml/features/disallow-doctype-decl", true);
      return aFactory.newSAXParser ();
    }
    catch (ParserConfigurationException | SAXException e)
    {
      LOG.error ("Unable to instantiate new SAXParser", e);
    }

    return null;
  }
}
