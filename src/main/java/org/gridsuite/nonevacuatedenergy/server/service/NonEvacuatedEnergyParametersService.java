/**
 * Copyright (c) 2024, RTE (http://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package org.gridsuite.nonevacuatedenergy.server.service;

import org.gridsuite.computation.dto.ReportInfos;
import org.gridsuite.nonevacuatedenergy.server.dto.nonevacuatedenergy.NonEvacuatedEnergyInputData;
import org.gridsuite.nonevacuatedenergy.server.dto.parameters.LoadFlowParametersValues;
import org.gridsuite.nonevacuatedenergy.server.service.nonevacuatedenergy.NonEvacuatedEnergyRunContext;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author Florent MILLOT <florent.millot at rte-france.com>
 */
@Service
public class NonEvacuatedEnergyParametersService {

    private final LoadFlowService loadFlowService;

    public NonEvacuatedEnergyParametersService(LoadFlowService loadFlowService) {
        this.loadFlowService = loadFlowService;
    }

    public NonEvacuatedEnergyRunContext createNonEvacuatedEnergyRunContext(UUID networkUuid, String variantId,
                                                          String receiver,
                                                          ReportInfos reportInfos,
                                                          String userId,
                                                          String provider,
                                                          UUID loadFlowParametersUuid,
                                                          NonEvacuatedEnergyInputData nonEvacuatedEnergyInputData) {
        NonEvacuatedEnergyRunContext nonEvacuatedEnergyRunContext = new NonEvacuatedEnergyRunContext(networkUuid,
                variantId,
                nonEvacuatedEnergyInputData,
                receiver,
                provider != null ? provider : "default-provider", // TODO : remove test on provider null when fix in powsybl-ws-commons will handle null provider
                reportInfos,
                userId);

        // complete nonEvacuatedEnergyRunContext with loadFlowParameters
        completeNonEvacuatedEnergyRunContext(nonEvacuatedEnergyRunContext, loadFlowParametersUuid);

        return nonEvacuatedEnergyRunContext;
    }

    private void completeNonEvacuatedEnergyRunContext(NonEvacuatedEnergyRunContext nonEvacuatedEnergyRunContext, UUID loadFlowParametersUuid) {
        LoadFlowParametersValues loadFlowParametersValues = loadFlowService.getLoadFlowParameters(loadFlowParametersUuid, nonEvacuatedEnergyRunContext.getProvider());
        nonEvacuatedEnergyRunContext.getNonEvacuatedEnergyInputData().setLoadFlowSpecificParameters(loadFlowParametersValues.specificParameters());
        nonEvacuatedEnergyRunContext.getNonEvacuatedEnergyInputData().getParameters().setLoadFlowParameters(loadFlowParametersValues.commonParameters());
    }
}
