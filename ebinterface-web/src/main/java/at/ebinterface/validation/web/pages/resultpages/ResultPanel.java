package at.ebinterface.validation.web.pages.resultpages;

import java.io.IOException;
import java.io.OutputStream;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.panel.EmptyPanel;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.handler.resource.ResourceStreamRequestHandler;
import org.apache.wicket.util.resource.AbstractResourceStreamWriter;
import org.jspecify.annotations.Nullable;

import com.helger.base.string.StringHelper;

import at.ebinterface.validation.dto.SignatureValidationResult;
import at.ebinterface.validation.rtr.VerificationServiceInvoker;
import at.ebinterface.validation.validator.ValidationResult;
import at.ebinterface.validation.web.panels.SignatureDetailsPanel;

public final class ResultPanel extends Panel
{
  public ResultPanel (final String id,
                      final ValidationResult validationResult,
                      @Nullable final byte [] pdf,
                      @Nullable final byte [] xml,
                      @Nullable final String log,
                      @Nullable final Class <? extends WebPage> returnPage)
  {
    super (id);

    final StringBuilder schemaVersion = new StringBuilder ();
    if (validationResult.getDeterminedEbInterfaceVersion () != null)
    {
      schemaVersion.append (validationResult.getDeterminedEbInterfaceVersion ().getCaption ());
      if (validationResult.getDeterminedEbInterfaceVersion ().supportsSigning ())
        schemaVersion.append (validationResult.getDeterminedEbInterfaceVersion ().isSigned () ? " (signiert)"
                                                                                              : " (unsigniert)");
    }

    final Label schemaVersionLabel;
    final Label schemaVersionLabelNoOk;
    if (schemaVersion.length () > 0)
    {
      // Add a label with the schema version
      schemaVersionLabel = new Label ("schemaVersion", Model.of (schemaVersion.toString ()));
      schemaVersionLabelNoOk = new Label ("schemaVersion", Model.of (schemaVersion.toString ()));
    }
    else
    {
      schemaVersionLabel = new Label ("schemaVersion", Model.of ("Es wurde keine gültige Version erkannt."));
      schemaVersionLabelNoOk = new Label ("schemaVersion", Model.of ("Es wurde keine gültige Version erkannt."));
    }

    // Schema OK Container
    final WebMarkupContainer schemaOkContainer = new WebMarkupContainer ("schemvalidationOK");
    schemaOkContainer.add (schemaVersionLabel);
    add (schemaOkContainer);

    // Schema NOK Container
    final WebMarkupContainer schemaNOkContainer = new WebMarkupContainer ("schemvalidationNOK");
    schemaNOkContainer.add (schemaVersionLabelNoOk);
    schemaNOkContainer.add (new Label ("schemaValidationError",
                                       Model.of (validationResult.getSchemaValidationErrorMessage ())));
    add (schemaNOkContainer);

    // Schema is OK
    if (StringHelper.isEmpty (validationResult.getSchemaValidationErrorMessage ()))
    {
      schemaOkContainer.setVisible (true);
      schemaNOkContainer.setVisible (false);
    }
    // Schema NOK
    else
    {
      schemaOkContainer.setVisible (false);
      schemaNOkContainer.setVisible (true);
    }

    // Signature result container
    final WebMarkupContainer signatureResultContainer = new WebMarkupContainer ("signatureResultContainer");
    // If no signature is applied we do not show the containers
    if (validationResult.getDeterminedEbInterfaceVersion () == null ||
        !validationResult.getDeterminedEbInterfaceVersion ().isSigned () ||
        !VerificationServiceInvoker.isActivated ())
    {
      signatureResultContainer.setVisibilityAllowed (false);
    }

    // Get the result details for the signature
    final SignatureValidationResult signatureValidationResult = new SignatureValidationResult (validationResult.getVerifyDocumentResponse ());

    // Signature
    signatureResultContainer.add (new SignatureDetailsPanel ("signatureDetails",
                                                             Model.of (Boolean.valueOf (signatureValidationResult.isSignatureValid ())),
                                                             Model.of (signatureValidationResult.getSignatureText ())));

    // Certificate
    signatureResultContainer.add (new SignatureDetailsPanel ("certificateDetails",
                                                             Model.of (Boolean.valueOf (signatureValidationResult.isCertificateValid ())),
                                                             Model.of (signatureValidationResult.getCertificateText ())));

    // Manifest
    signatureResultContainer.add (new SignatureDetailsPanel ("manifestDetails",
                                                             Model.of (Boolean.valueOf (signatureValidationResult.isManifestValid ())),
                                                             Model.of (signatureValidationResult.getManifestText ())));

    add (signatureResultContainer);

    // Log Container
    final WebMarkupContainer mappingContainer = new WebMarkupContainer ("mappingLog");
    add (mappingContainer);

    final WebMarkupContainer errorContainer = new WebMarkupContainer ("mappingLogError");
    mappingContainer.add (errorContainer);
    errorContainer.setVisible (true);

    if (log != null)
    {
      mappingContainer.setVisible (true);

      final Label slog = new Label ("logErrorPanel", Model.of (log.trim ()));
      errorContainer.add (slog.setEscapeModelStrings (false));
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
