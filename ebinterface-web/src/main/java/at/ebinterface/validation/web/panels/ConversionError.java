package at.ebinterface.validation.web.panels;

import java.io.Serializable;
import java.util.Locale;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.string.StringHelper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.diagnostics.error.IError;

/**
 * A single error of a document conversion, prepared for display. Unlike {@link IError} it is
 * serialisable, so it can be part of a Wicket page.
 */
@Immutable
public final class ConversionError implements Serializable
{
  private final String m_sPath;
  private final String m_sMessage;

  private ConversionError (@NonNull final String sPath, @NonNull final String sMessage)
  {
    m_sPath = sPath;
    m_sMessage = sMessage;
  }

  /**
   * @return The path of the affected element exactly as reported, e.g. an XPath. Never
   *         <code>null</code> but maybe empty if the error has no location.
   */
  @NonNull
  public String getPath ()
  {
    return m_sPath;
  }

  /**
   * @return The error message exactly as reported. Never <code>null</code>.
   */
  @NonNull
  public String getMessage ()
  {
    return m_sMessage;
  }

  /**
   * Create a displayable error from the passed error.
   *
   * @param aError
   *        The source error. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The locale to resolve the error text. May not be <code>null</code>.
   * @return The new object. Never <code>null</code>.
   */
  @NonNull
  public static ConversionError create (@NonNull final IError aError, @NonNull final Locale aDisplayLocale)
  {
    return new ConversionError (StringHelper.getNotNull (aError.getErrorFieldName ()).trim (),
                                StringHelper.getNotNull (aError.getErrorText (aDisplayLocale)).trim ());
  }

  /**
   * Create displayable errors from the passed errors.
   *
   * @param aErrors
   *        The source errors. May not be <code>null</code>.
   * @param aDisplayLocale
   *        The locale to resolve the error texts. May not be <code>null</code>.
   * @return A new list in the order of the source errors. Never <code>null</code>.
   */
  @NonNull
  public static ICommonsList <ConversionError> createList (@NonNull final Iterable <? extends IError> aErrors,
                                                           @NonNull final Locale aDisplayLocale)
  {
    final ICommonsList <ConversionError> ret = new CommonsArrayList <> ();
    for (final IError aError : aErrors)
      ret.add (create (aError, aDisplayLocale));
    return ret;
  }
}
