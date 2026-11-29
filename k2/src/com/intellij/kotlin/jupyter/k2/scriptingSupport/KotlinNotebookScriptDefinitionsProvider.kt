// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.kotlin.jupyter.k2.scriptingSupport

import com.intellij.kotlin.jupyter.core.scriptingSupport.definitions.notebookScriptDefinitionWrapper
import com.intellij.openapi.project.Project
import kotlin.script.experimental.api.ScriptEvaluationConfiguration
import kotlin.script.experimental.host.ScriptDefinition
import kotlin.script.experimental.host.ScriptingHostConfiguration
import kotlin.script.experimental.intellij.ScriptDefinitionsProvider

/**
 * Provides the Kotlin Notebook script definition to the Kotlin plugin.
 *
 * Since 2026.3 the Kotlin plugin only collects definitions from `scriptDefinitionsProvider` extensions
 * (the `scriptDefinitionsSource` extension point was removed), and it rebuilds every provided definition
 * as a plain `ScriptDefinition.FromConfigurations`. Only the compilation and evaluation configurations
 * survive, so matching falls back to the configured file extension: the custom `isScript` override of
 * [com.intellij.kotlin.jupyter.k2.scriptingSupport.definition.K2NotebookScriptDefinitionsWrapper] is not
 * consulted by the IDE any more.
 */
class KotlinNotebookScriptDefinitionsProvider(val project: Project) : ScriptDefinitionsProvider {
    override val id: String = "KotlinNotebookScriptDefinitionsProvider"

    override fun provideDefinitions(
        baseHostConfiguration: ScriptingHostConfiguration,
        loadedScriptDefinitions: List<ScriptDefinition>,
    ): Iterable<ScriptDefinition> {
        val definition = project.notebookScriptDefinitionWrapper.compilationScriptDefinition
        return listOf(
            ScriptDefinition(
                definition.compilationConfiguration,
                definition.evaluationConfiguration ?: ScriptEvaluationConfiguration.Default,
            )
        )
    }
}
