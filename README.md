![ebInterface Logo](https://github.com/pliegl/ebinterface/blob/master/site/images/logo.jpg?raw=true "ebInterface e-Invoice standard")

# ebInterface Web [![Build Status](https://travis-ci.org/austriapro/ebinterface-web.svg)](https://travis-ci.org/austriapro/ebinterface-web)

ebInterface Web allows to validate ebInterface instances according to ebInterface XML Schema version 3.0, 3.02, 4.0, 4.1, 4.2, 4.3, 5.0, 6.0 and 6.1.
Furthermore, XML instances may be converted to human-readable HTML representations as well as PDF files.

The validation includes XML Schema conformance, conformance to predefined Schematron rules and the validation of digital signatures. For the validation of digital signatures the Web Service of [Rundfunk & Telekom Regulierungs-GmbH](http://www.rtr.at) [https://pruefung.signatur.rtr.at/](https://pruefung.signatur.rtr.at/) is used.

The visualization service allows to generate HTML output based on XSLT stylesheets. In addition PDF files may be generated, using the components from [ebinterface-rendering](https://github.com/austriapro/ebinterface-rendering). For PDF output, documents of all ebInterface versions are first upgraded to ebInterface 6.1 with the upgrader of [ph-ebinterface](https://github.com/phax/ph-ebinterface) and rendered with a report tailored to 6.1; documents that cannot be upgraded are rendered with the generic report.

Furthermore, ebInterface Web allows to transform a given ebInterface XML instance to other document formats, using the document mappings provided in [ebinterface-mappings](https://github.com/austriapro/ebinterface-mappings)

The validation contains two main artifacts

 * *ebinterface-core.* This module contains the validation logic for ebInterface instances, the logic for applying stylesheets to ebInterface instances, as well as the Web Service client for the RTR Web Service
 * *ebinterface-web.* This module contains a Web frontend for the *ebinterface-core* module. Currently, this module is being extended to support PDF generation and ebInterface mappings as well.

## Dependencies

*ebinterface-web* is based on several projects.

 * [ebinterface-rendering](https://github.com/austriapro/ebinterface-rendering): PDF rendering
 * [ebinterface-ubl-mapping](https://github.com/austriapro/ebinterface-ubl-mapping): UBL <-> ebInterface mapping
 * [ebinterface-xrechnung-mapping](https://github.com/austriapro/ebinterface-xrechnung-mapping): XRechnung <-> ebInterface mapping

Please note that all these projects are now available on Maven Central.

## Prerequisites

Please note, that the RTR Web Service is not open to the public, but requires credentials for its HTTP basic authentication in order to be accessed. Username and password must be provided in a properties file named ```rtr.properties```, which must contain the following values:

``` 
rtr.username=<username>
rtr.password=<password>
```

Place the file under `ebinterface-web/src/main/resources/rtr.properties`

Username and password may be requested from RTR directly, and are not provided in this GitHub repository.

:green_heart: Pull requests are greatly appreciated and welcomed.


## Docker

To build a docker image and push it to the docker hub, run the following commands (requires write access to https://hub.docker.com/r/ebinterface/validator-web/):

- `docker build -t ebinterface/validator-web .`
- `docker push ebinterface/validator-web:latest`

The image is built from the local WAR file in `ebinterface-web/target`, so run `mvn clean package` first.
It contains a Docker `HEALTHCHECK` based on `/`, so the container is reported as `healthy` as soon as the web application answers.

# News and noteworthy

v2.0.1 - work in progress

v2.0.0 - 2026-12-14
* Moved to Java 25, Jakarta EE and the current ph-* stack (ph-commons 12, ph-oton 10, ph-ebinterface 8.2, peppol-commons 13, ph-ubl 10)
* Updated to Wicket 10, JAXB 4 / JAX-WS 4 (Jakarta) and SLF4J 2
* Added support for the validation and visualisation of ebInterface 6.0 and 6.1
* PDF output: all ebInterface versions are upgraded to ebInterface 6.1 and rendered with a report tailored to 6.1; documents that cannot be upgraded are rendered with the generic report
* Updated to the latest JasperReports 6.x
* PDF report: fixed the title and base quantity, HTML encode field values in HTML markup text fields and let the VAT rate cells stretch
* Added PDF generation to the labs page
* ebInterface to XRechnung conversion now creates XRechnung 3.0 (via ebinterface-xrechnung-mapping 4.0.1)
* Security: escaped the error field names and texts of the UBL/XRechnung conversion results (XSS)
* Security: XML validation uses Apache Commons Secure XML, so external entities and DTDs are never resolved
* A new XML Schema `Validator` is created per validation, as validators are not thread-safe
* Improved the conversion error panel and avoided inline styles
* The application mode (service or labs) is selected via the environment variable `APPLICATION_PATH` or the system property `application.path`
* Removed the old start page, the ZUGFeRD report and the Schematron rules for ebInterface 4.x
* The Docker image is based on Tomcat 10.1 with Temurin JRE 25 and has a `HEALTHCHECK`
* Removed the Travis CI configuration

v1.0.9 - 2020-04-01
* Back to Java 8 as the baseline
* Updated to ph-commons 9.4.1 and parent POM 1.11.1
* Added the licence to the project
* Added the JAX-WS dependencies

v1.0.8 - 2019-10-14
* Updated to Wicket 8

v1.0.7 - 2019-10-01
* Renamed module `ebinterface-core` to `ebinterface-web-core`
* Added ebInterface to UBL conversion
* Added ebInterface to XRechnung and XRechnung to ebInterface conversion
* Added support for UBL CreditNotes
* Extracted the Schematron validation to a separate tab
* Added separate result pages for the conversions
* Added a standalone Jetty runner for testing
* Multi-version build and Docker `finalName` fix

Before v1.0.7 (2015-2019, no release tags)
* 2019-04: removed the ZUGFeRD conversion
* 2018-09 to 2018-12: new layout of check.ebinterface.at, added validation of ebInterface 5.0, new service and labs pages
* 2017-09: added Docker support
* 2017-01: added validation of ebInterface 4.3
* 2016-01: introduced ebInterface PDF rendering and the UBL to ebInterface mapping
* 2015-12: added validation of ebInterface 4.2; made the RTR signature verification fail-safe
* 2015-04-20: initial version 1.0.5 with validation of ebInterface 3.0, 3.02, 4.0 and 4.1 and HTML visualisation
