/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2026 AUSTRIAPRO
 */
package at.ebinterface.validation.parser;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;

import com.helger.annotation.Nonempty;
import com.helger.base.string.StringHelper;
import com.helger.ebinterface.EEbInterfaceVersion;

public class EbiVersion
{
  private final EEbInterfaceVersion m_eVersion;
  private final boolean m_bSigned;
  private final String m_sSignatureNamespacePrefix;

  public EbiVersion (@NonNull final EEbInterfaceVersion eVersion, final boolean bSigned, @NonNull final String sSignatureNamespacePrefix)
  {
    m_eVersion = eVersion;
    m_bSigned = bSigned;
    m_sSignatureNamespacePrefix = sSignatureNamespacePrefix;
  }

  @NonNull
  public EEbInterfaceVersion getVersion ()
  {
    return m_eVersion;
  }

  public boolean supportsSigning ()
  {
    return m_eVersion.ordinal () < EEbInterfaceVersion.V50.ordinal ();
  }

  public boolean isSigned ()
  {
    return m_bSigned;
  }

  @NonNull
  public String getSignatureNamespacePrefix ()
  {
    return m_sSignatureNamespacePrefix;
  }

  @NonNull
  @Nonempty
  public String getCaption ()
  {
    return "ebInterface " + m_eVersion.getVersion ().getAsString (false, true);
  }

  /**
   * Determines the correct ebInterface version
   *
   * @param aDoc
   *        XML document to parse. May be <code>null</code>.
   * @return The version or <code>null</code> if the document is not a supported ebInterface
   *         document.
   */
  @Nullable
  public static EbiVersion getEbInterfaceDetails (@Nullable final Document aDoc)
  {
    final EbiDeterminator customHandler = EbiDeterminator.parse (aDoc);
  
    // Map it to an enumeration
    final String sFoundNS = customHandler.getFoundNameSpace ();
    if (StringHelper.isNotEmpty (sFoundNS))
      for (final EEbInterfaceVersion v : EEbInterfaceVersion.values ())
        if (v.getNamespaceURI ().equals (sFoundNS))
        {
          // Set whether its signed or not
          // Set the NS of the Signature element
          return new EbiVersion (v, customHandler.isContainsSignature (), customHandler.getSignatureNamespacePrefix ());
        }
  
    return null;
  }
}
