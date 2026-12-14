package at.ebinterface.validation.web.pages.convert.result;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.request.handler.resource.ResourceStreamRequestHandler;
import org.apache.wicket.util.resource.AbstractResourceStreamWriter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import at.ebinterface.validation.web.panels.ConversionError;
import at.ebinterface.validation.web.panels.ConversionErrorPanel;

public final class ResultPanelEbiToXRechnung extends Panel
{
  public ResultPanelEbiToXRechnung (final String id,
                                    final byte [] xml,
                                    @NonNull final List <ConversionError> aConversionErrors,
                                    @Nullable final Class <? extends WebPage> returnPage)
  {
    super (id);

    // Log Containers
    final WebMarkupContainer mappingLogSuccessContainer = new WebMarkupContainer ("mappingLogSuccess");
    add (mappingLogSuccessContainer);

    final WebMarkupContainer mappingLogErrorContainer = new WebMarkupContainer ("mappingLogError");
    add (mappingLogErrorContainer);

    if (!aConversionErrors.isEmpty ())
    {
      mappingLogSuccessContainer.setVisible (false);
      mappingLogErrorContainer.setVisible (true);

      mappingLogErrorContainer.add (new ConversionErrorPanel ("logErrorPanel", aConversionErrors));
    }
    else
    {
      mappingLogSuccessContainer.setVisible (true);
      mappingLogErrorContainer.setVisible (false);
    }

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
                                                                                       "XRechnung-Invoice.xml");
        getRequestCycle ().scheduleRequestHandlerAfterCurrent (handler);
      }
    };
    xmllink.setVisible (xml != null);
    add (xmllink);

    add (new Link <> ("returnLink")
    {
      @Override
      public void onClick ()
      {
        setResponsePage (returnPage);
      }
    }.setVisibilityAllowed (returnPage != null));
  }
}
