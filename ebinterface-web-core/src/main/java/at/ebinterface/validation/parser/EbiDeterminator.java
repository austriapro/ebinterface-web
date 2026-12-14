/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2026 AUSTRIAPRO
 */
package at.ebinterface.validation.parser;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.helger.annotation.concurrent.Immutable;
import com.helger.xsds.xmldsig.CXMLDSig;

/**
 * Custom handler for ebInterface XML instances. Use {@link #parse(Node)} to create an instance.
 *
 * @author pl
 */
@Immutable
public final class EbiDeterminator
{
  /**
   * The mutable state used while traversing the nodes.
   */
  private static final class ParseState
  {
    private String m_sFoundNameSpace = "";
    private boolean m_bContainsSignature = false;
    private String m_sSignatureNamespacePrefix = "";
  }

  // ebInterface Namespace
  private final String m_sFoundNameSpace;
  // Indicates whether the file is signed or not
  private final boolean m_bContainsSignature;
  // Namespace Prefix of the Signature element
  private final String m_sSignatureNamespacePrefix;

  private EbiDeterminator (@NonNull final ParseState aState)
  {
    m_sFoundNameSpace = aState.m_sFoundNameSpace;
    m_bContainsSignature = aState.m_bContainsSignature;
    m_sSignatureNamespacePrefix = aState.m_sSignatureNamespacePrefix;
  }

  private static void _evalElement (@NonNull final Element aElem, @NonNull final ParseState aState)
  {
    if ("Invoice".equals (aElem.getLocalName ()))
    {
      aState.m_sFoundNameSpace = aElem.getNamespaceURI ();
    }
    else
      if (CXMLDSig.NAMESPACE_URI.equals (aElem.getNamespaceURI ()) && "Signature".equals (aElem.getLocalName ()))
      {
        aState.m_bContainsSignature = true;

        // Get the namespace prefix of the signature element
        aState.m_sSignatureNamespacePrefix = aElem.getPrefix ();
      }
  }

  private static void _parseRecursive (@NonNull final Node aNode, @NonNull final ParseState aState)
  {
    if (aNode.getNodeType () == Node.ELEMENT_NODE)
      _evalElement ((Element) aNode, aState);

    final NodeList aNodeList = aNode.getChildNodes ();
    for (int i = 0; i < aNodeList.getLength (); i++)
    {
      final Node aCurrentNode = aNodeList.item (i);
      if (aCurrentNode.getNodeType () == Node.ELEMENT_NODE)
      {
        // calls this method for all the children which is Element
        _parseRecursive (aCurrentNode, aState);
      }
    }
  }

  @NonNull
  public String getFoundNameSpace ()
  {
    return m_sFoundNameSpace;
  }

  public boolean isContainsSignature ()
  {
    return m_bContainsSignature;
  }

  @NonNull
  public String getSignatureNamespacePrefix ()
  {
    return m_sSignatureNamespacePrefix;
  }

  /**
   * Parse the passed node and all its descendant elements.
   *
   * @param aNode
   *        The node to parse. May be <code>null</code>.
   * @return The parsed information. Never <code>null</code>.
   */
  @NonNull
  public static EbiDeterminator parse (@Nullable final Node aNode)
  {
    final ParseState aState = new ParseState ();
    if (aNode != null)
      _parseRecursive (aNode, aState);
    return new EbiDeterminator (aState);
  }
}
