#
# The MIT License (MIT)
#
# Copyright (c) 2015-2026 AUSTRIAPRO
#

wsimport -keep -s ebinterface-core/src/main/java -p at.ebinterface.validation.rtr.generated -extension -wsdllocation /webservice/VerificationService.wsdl -catalog ebinterface-core/src/main/resources/webservice/catalog.xml https://pruefung.signatur.rtr.at/signature-verification/services/VerificationService?wsdl
