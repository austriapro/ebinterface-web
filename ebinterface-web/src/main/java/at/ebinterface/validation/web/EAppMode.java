package at.ebinterface.validation.web;

import org.apache.wicket.Page;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.base.id.IHasID;
import com.helger.base.lang.EnumHelper;
import com.helger.base.string.StringHelper;

import at.ebinterface.validation.web.pages.LabsPage;
import at.ebinterface.validation.web.pages.ServicePage;

/**
 * The special application modes, that use a different home page. The mode is selected via the
 * environment variable {@value #ENV_VAR_NAME}.
 */
public enum EAppMode implements IHasID <String>
{
  SERVICE ("service", ServicePage.class),
  LABS ("labs", LabsPage.class);

  public static final EAppMode DEFAULT = SERVICE;

  public static final String SYSTEM_PROPERTY = "application.path";

  /**
   * The name of the environment variable that contains the ID of the application mode.
   */
  public static final String ENV_VAR_NAME = "APPLICATION_PATH";

  private static final Logger LOGGER = LoggerFactory.getLogger (EAppMode.class);

  private final String m_sID;
  private final Class <? extends Page> m_aHomePageClass;

  EAppMode (@NonNull @Nonempty final String sID, @NonNull final Class <? extends Page> aHomePageClass)
  {
    m_sID = sID;
    m_aHomePageClass = aHomePageClass;
  }

  @NonNull
  @Nonempty
  public String getID ()
  {
    return m_sID;
  }

  /**
   * @return The home page class of this application mode. Never <code>null</code>.
   */
  @NonNull
  public Class <? extends Page> getHomePageClass ()
  {
    return m_aHomePageClass;
  }

  @Nullable
  public static EAppMode getFromIDOrNull (@Nullable final String sID)
  {
    return EnumHelper.getFromIDOrNull (EAppMode.class, sID);
  }

  /**
   * Determine the application mode from the environment variable {@value #ENV_VAR_NAME}.
   *
   * @return The application mode or <code>null</code> if the environment variable is not set or
   *         contains an unknown value. In that case the default home page is used.
   */
  @NonNull
  public static EAppMode autoDetect ()
  {
    // Fallback to system property
    String sAppPath = System.getProperty (SYSTEM_PROPERTY);
    if (StringHelper.isEmpty (sAppPath))
    {
      // Environment variable afterwards
      sAppPath = System.getenv (ENV_VAR_NAME);
    }

    if (StringHelper.isEmpty (sAppPath))
    {
      LOGGER.debug (ENV_VAR_NAME + " not set, always returning default homepage");
      return DEFAULT;
    }

    final EAppMode eAppMode = getFromIDOrNull (sAppPath);
    if (eAppMode == null)
    {
      LOGGER.info ("Could not determine type of landing page from " +
                   ENV_VAR_NAME +
                   " value '" +
                   sAppPath +
                   "', using default");
      return DEFAULT;
    }

    LOGGER.info ("Homepage is " + eAppMode.getHomePageClass ().getSimpleName ());
    return eAppMode;
  }
}
