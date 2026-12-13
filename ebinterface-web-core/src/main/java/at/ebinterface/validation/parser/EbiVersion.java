/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2026 AUSTRIAPRO
 */
package at.ebinterface.validation.parser;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonempty;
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
}
