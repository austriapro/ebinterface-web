package at.ebinterface.validation.web.standalone;

import com.helger.annotation.concurrent.Immutable;
import com.helger.photon.jetty.JettyStarter;

import at.ebinterface.validation.web.EAppMode;

/**
 * Run as a standalone web application in Jetty on port 8080.<br>
 * http://localhost:8080/
 *
 * @author Philip Helger
 */
@Immutable
public final class RunInJettyEBIWEB
{
  public static void main (final String [] args) throws Exception
  {
    // Select application
    System.setProperty (EAppMode.SYSTEM_PROPERTY, EAppMode.SERVICE.getID ());

    new JettyStarter (RunInJettyEBIWEB.class).setPort (8080).run ();
  }
}
