package at.ebinterface.validation.web.pages.convert.result;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.panel.EmptyPanel;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.request.handler.resource.ResourceStreamRequestHandler;
import org.apache.wicket.util.resource.AbstractResourceStreamWriter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import at.ebinterface.validation.web.panels.ConversionError;
import at.ebinterface.validation.web.panels.ConversionErrorPanel;

public final class ResultPanelXRechnungToEbi extends Panel
{
  public ResultPanelXRechnungToEbi (final String id,
                                    final byte [] pdf,
                                    final byte [] xml,
                                    @NonNull final List <ConversionError> aConversionErrors,
                                    @Nullable final Class <? extends WebPage> returnPage)
  {
    super (id);

    // Log Container
    final WebMarkupContainer mappingContainer = new WebMarkupContainer ("mappingLog");
    add (mappingContainer);

    final WebMarkupContainer errorContainer = new WebMarkupContainer ("mappingLogError");
    mappingContainer.add (errorContainer);
    errorContainer.setVisible (true);

    if (!aConversionErrors.isEmpty ())
    {
      mappingContainer.setVisible (true);

      errorContainer.add (new ConversionErrorPanel ("logErrorPanel", aConversionErrors));
    }
    else
    {
      mappingContainer.setVisible (false);

      final EmptyPanel slog = new EmptyPanel ("logErrorPanel");
      errorContainer.add (slog);
    }

    add (new Link <> ("returnLink")
    {
      @Override
      public void onClick ()
      {
        setResponsePage (returnPage);
      }
    }.setVisibilityAllowed (returnPage != null));

    final Link <Void> pdflink = new Link <> ("linkPDFDownload")
    {
      @Override
      public void onClick ()
      {
        final AbstractResourceStreamWriter rstream = new AbstractResourceStreamWriter ()
        {
          @Override
          public void write (final OutputStream output) throws IOException
          {
            output.write (pdf);
          }
        };

        final ResourceStreamRequestHandler handler = new ResourceStreamRequestHandler (rstream,
                                                                                       "ebInterface-Invoice.pdf");
        getRequestCycle ().scheduleRequestHandlerAfterCurrent (handler);
      }
    };
    pdflink.setVisible (pdf != null);
    // Add a PDF-download button
    add (pdflink);

    final Link <Void> xmllink = new Link <> ("linkXMLDownload")
    {
      @Override
      public void onClick ()
      {
        final AbstractResourceStreamWriter rstream = new AbstractResourceStreamWriter ()
        {
          @Override
          public void write (final OutputStream output) throws IOException
          {
            output.write (xml);
          }
        };

        final ResourceStreamRequestHandler handler = new ResourceStreamRequestHandler (rstream,
                                                                                       "ebInterface-Invoice.xml");
        getRequestCycle ().scheduleRequestHandlerAfterCurrent (handler);
      }
    };
    xmllink.setVisible (xml != null);
    // Add a PDF-download button
    add (xmllink);
  }
}
