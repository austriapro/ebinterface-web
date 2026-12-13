package at.ebinterface.validation.web.pages.convert.result;

import java.util.List;

import org.apache.wicket.markup.html.WebPage;
import org.jspecify.annotations.NonNull;

import at.ebinterface.validation.web.pages.BasePage;
import at.ebinterface.validation.web.panels.ConversionError;

/**
 * Used to show the results of the conversion from UBL to ebInterface
 *
 * @author Philip Helger
 */
public final class ResultPageUblToEbi extends BasePage
{
  public ResultPageUblToEbi (final byte [] pdf,
                             final byte [] xml,
                             @NonNull final List <ConversionError> aConversionErrors,
                             final Class <? extends WebPage> returnPage)
  {
    final ResultPanelUblToEbi resultPanel = new ResultPanelUblToEbi ("ublToEbiResultPanel", pdf, xml, aConversionErrors, returnPage);
    add (resultPanel);
  }
}
