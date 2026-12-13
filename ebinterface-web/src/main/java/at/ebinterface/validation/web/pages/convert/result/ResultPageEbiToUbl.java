package at.ebinterface.validation.web.pages.convert.result;

import java.util.List;

import org.apache.wicket.markup.html.WebPage;
import org.jspecify.annotations.NonNull;

import at.ebinterface.validation.web.pages.BasePage;
import at.ebinterface.validation.web.panels.ConversionError;

/**
 * Used to show the results of a transformation from ebInterface to UBL
 *
 * @author Philip Helger
 */
public final class ResultPageEbiToUbl extends BasePage
{
  public ResultPageEbiToUbl (final byte [] xml, @NonNull final List <ConversionError> aConversionErrors, final Class <? extends WebPage> returnPage)
  {
    final ResultPanelEbiToUbl resultPanel = new ResultPanelEbiToUbl ("ebiToUblResultPanel", xml, aConversionErrors, returnPage);
    add (resultPanel);
  }
}
