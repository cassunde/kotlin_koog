package com.cassunde.agent.samples.strategy

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.dsl.builder.node
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import com.cassunde.agent.llm.models.LFM3_LATEST

class AgentCondition(
    agentConditionFreeService: AgentConditionFreeService,
    agentConditionAuditService: AgentConditionAuditService
    ) {
    val routeStrategy = strategy<String, String>("auditory") {
        val classificationNode by node<String, RequestClassification>("classification-node") { input ->
            val decision = if (input.contains("critic") || input.contains("finance") ){
                Classification.AUDIT
            }else {
                Classification.PROCESS
            }
            RequestClassification(input, decision);
        }

        val auditNode by node<String, String>("audit-note") { command ->
            agentConditionAuditService.processAudit(command)
        }

        val freeNode by node<String, String>("free-note") { command ->
            agentConditionFreeService.processFree(command)
        }

        edge(nodeStart forwardTo classificationNode)
        edge(classificationNode forwardTo auditNode
                onCondition { it.classification == Classification.AUDIT }
                transformed { it.command }
        )
        edge(classificationNode forwardTo freeNode
                onCondition { it.classification == Classification.PROCESS }
                transformed { it.command }
        )
        edge(freeNode forwardTo nodeFinish)
        edge(auditNode forwardTo nodeFinish)
    }

    val agentAudit = AIAgent(
        promptExecutor = simpleOllamaAIExecutor(),
        llmModel = LFM3_LATEST,
        strategy = routeStrategy
    )

    suspend fun run() : String {
        return agentAudit.run("critic I would like three products, one: Notebook Dell by $1000.00, Second: Keyboard Longitech MX22 by $34,00 and last a Bag by $50.00 ")
    }
}

suspend fun main() {
    val agentConditionAuditService = AgentConditionAuditService()
    val agentConditionFreeService = AgentConditionFreeService()
    val catalog: String = AgentCondition(agentConditionFreeService, agentConditionAuditService).run()
    print(catalog)
}