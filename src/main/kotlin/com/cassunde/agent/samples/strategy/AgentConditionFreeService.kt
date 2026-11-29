package com.cassunde.agent.samples.strategy

class AgentConditionFreeService {
    fun processFree(command: String) : String {
        return "Running in FREE, the command is $command"
    }
}