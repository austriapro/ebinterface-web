package at.ebinterface.validation.web.pages;

import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.markup.head.JavaScriptReferenceHeaderItem;
import org.apache.wicket.markup.html.CrossOrigin;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.markup.html.internal.HtmlHeaderContainer;
import org.apache.wicket.request.resource.PackageResourceReference;

import at.ebinterface.validation.web.css.CssReference;
import at.ebinterface.validation.web.js.JsReference;
import at.ebinterface.validation.web.pages.images.ImagesLogoAccessor;

/**
 * Base page for all web pages<br>
 * Note: don't rename
 *
 * @author pl
 */
public abstract class BasePage extends WebPage
{
  /**
   * The CDN path of the Bootstrap version used. The Bootstrap stylesheet and JavaScript are rendered
   * via Wicket and not as static elements in BasePage.html, so that they get the nonce required by
   * the Content Security Policy.
   */
  private static final String BOOTSTRAP_CDN_PATH = "https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/";
  private static final String BOOTSTRAP_CSS_INTEGRITY = "sha384-yEPZ7jP9S0QKiUQ0m3jjsO4ProIW7wvR9gXkI7JOGa2XVsw53Yke2bsdkBbjmmiX";
  private static final String BOOTSTRAP_JS_INTEGRITY = "sha384-WyOxWvTyr1QaMPfiPJSv76iReVthorl5uWlFtZPyK0IEB0hGzo9y5Bp9mYanr8Bu";

  /**
   * The CDN path of the Font Awesome version used. It contains both the stylesheet and the web fonts
   * it references, so this path is also allowed as font source in the Content Security Policy.
   */
  public static final String FONTAWESOME_CDN_PATH = "https://use.fontawesome.com/releases/v5.3.1/";
  private static final String FONTAWESOME_CSS_INTEGRITY = "sha384-mzrmE5qonljUremFsqc01SB46JvROS7bZs3IO2EmfFsd15uHvIt+Y8vEf7N7fWAU";

  /**
   * Constructor
   */
  public BasePage ()
  {
    add (new Image ("ebInterface-logo", new PackageResourceReference (ImagesLogoAccessor.class, "ebinterface-logo.png")));
    add (new Image ("wko-logo", new PackageResourceReference (ImagesLogoAccessor.class, "wko-logo.png")));
  }

  @Override
  public void internalRenderHead (final HtmlHeaderContainer container)
  {
    // External stylesheets first, so that the own stylesheets can override them
    container.getHeaderResponse ()
             .render (CssHeaderItem.forUrl (BOOTSTRAP_CDN_PATH + "dist/css/bootstrap.min.css")
                                   .setIntegrity (BOOTSTRAP_CSS_INTEGRITY)
                                   .setCrossOrigin (CrossOrigin.ANONYMOUS));
    container.getHeaderResponse ()
             .render (CssHeaderItem.forUrl (FONTAWESOME_CDN_PATH + "css/all.css")
                                   .setIntegrity (FONTAWESOME_CSS_INTEGRITY)
                                   .setCrossOrigin (CrossOrigin.ANONYMOUS));

    final PackageResourceReference cssFile_wko = new PackageResourceReference (CssReference.class, "wkostyle.css");
    final CssHeaderItem cssItem_wko = CssHeaderItem.forReference (cssFile_wko);

    final PackageResourceReference cssFile_page = new PackageResourceReference (CssReference.class, "style.css");
    final CssHeaderItem cssItem_page = CssHeaderItem.forReference (cssFile_page);

    container.getHeaderResponse ().render (cssItem_wko);
    container.getHeaderResponse ().render (cssItem_page);

    final PackageResourceReference jsReference = new PackageResourceReference (JsReference.class, "fileLabelChecker.js");
    final JavaScriptReferenceHeaderItem headerItem = JavaScriptHeaderItem.forReference (jsReference);
    container.getHeaderResponse ().render (headerItem);

    container.getHeaderResponse ()
             .render (JavaScriptHeaderItem.forUrl (BOOTSTRAP_CDN_PATH + "dist/js/bootstrap.bundle.min.js")
                                          .setIntegrity (BOOTSTRAP_JS_INTEGRITY)
                                          .setCrossOrigin (CrossOrigin.ANONYMOUS)
                                          .setDefer (true));
    super.internalRenderHead (container);
  }
}
