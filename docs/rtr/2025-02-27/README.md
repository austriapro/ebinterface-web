# RTR signature verification service - documentation as of 2025-02-27

Source page: https://www.rtr.at/TKP/was_wir_tun/vertrauensdienste/Signatur/signaturpruefung/Pruefung_Details.de.html

Downloaded on 2026-12-14.

| File | Document | Version | Date | SHA-256 |
|------|----------|---------|------|---------|
| `Dokumentation---WebService-Schnittstelle.pdf` | Webservice Schnittstelle für das Signaturprüfservice - Konzept und Dokumentation | 1.7 | 2025-02-27 | `f72490eb15073ef0a0919effc5dd9935af4ef6671986c6dd95ccd5fd788799af` |
| `Signaturpruefservice_dokumentation.pdf` | Signaturprüfservice Projektdokumentation | 2.2.0 | 2025-02-27 | `83fb6f4164e7619208eb194550801c7e81518104045124cb97b0200462f75ebc` |

The WSDL itself is not published on the RTR page. It is served by the service at
`https://pruefung.signatur.rtr.at/signature-verification/services/VerificationService?wsdl`,
which requires the HTTP Basic credentials from `rtr.properties`.
