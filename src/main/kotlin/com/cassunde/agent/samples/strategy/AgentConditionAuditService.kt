package com.cassunde.agent.samples.strategy

class AgentConditionAuditService {
    fun processAudit(command: String) : String {
        return "Running in audit, the command is $command"
    }
}