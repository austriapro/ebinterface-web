package at.ebinterface.validation.web.panels;

import java.util.List;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.jspecify.annotations.NonNull;

import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsOrderedMap;

/**
 * Shows the errors of a document conversion. Errors with the identical path are shown together
 * below that path, in the order of the first occurrence of each path. Paths and messages are shown
 * exactly as reported.
 */
public class ConversionErrorPanel extends Panel
{
  public ConversionErrorPanel (final String sID, @NonNull final List <ConversionError> aErrors)
  {
    super (sID);

    final ICommonsOrderedMap <String, ICommonsList <String>> aMessagesPerPath = new CommonsLinkedHashMap <> ();
    for (final ConversionError aError : aErrors)
      aMessagesPerPath.computeIfAbsent (aError.getPath (), k -> new CommonsArrayList <> ()).add (aError.getMessage ());

    final int nPaths = aMessagesPerPath.size ();
    add (new Label ("summary",
                    aErrors.size () + " Fehler an " + nPaths + (nPaths == 1 ? " Stelle" : " Stellen")));

    add (new ListView <> ("groups", new CommonsArrayList <> (aMessagesPerPath.keySet ()))
    {
      @Override
      protected void populateItem (final ListItem <String> aItem)
      {
        final String sPath = aItem.getModelObject ();
        aItem.add (new Label ("path", sPath).setVisible (!sPath.isEmpty ()));
        aItem.add (new Label ("nopath", "Ohne Ortsangabe").setVisible (sPath.isEmpty ()));
        aItem.add (new ListView <> ("messages", aMessagesPerPath.get (sPath))
        {
          @Override
          protected void populateItem (final ListItem <String> aMessageItem)
          {
            aMessageItem.add (new Label ("message", aMessageItem.getModelObject ()));
          }
        });
      }
    });
  }
}
