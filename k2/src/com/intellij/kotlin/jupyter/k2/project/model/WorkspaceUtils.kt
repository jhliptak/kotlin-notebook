// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.kotlin.jupyter.k2.project.model

import com.intellij.kotlin.jupyter.k2.scriptingSupport.KotlinNotebookScriptEntitySource
import com.intellij.platform.workspace.storage.MutableEntityStorage
import com.intellij.platform.workspace.storage.url.VirtualFileUrl
import org.jetbrains.kotlin.idea.core.script.modules.KotlinScriptLibraryEntity
import org.jetbrains.kotlin.idea.core.script.modules.KotlinScriptLibraryEntityBuilder
import org.jetbrains.kotlin.idea.core.script.modules.KotlinScriptLibraryEntityId
import org.jetbrains.kotlin.idea.core.script.modules.modifyKotlinScriptLibraryEntity

/**
 * [KotlinScriptLibraryEntityId.scope] for libraries created by Kotlin Notebook.
 *
 * The scope is part of the library identity and its presentable name, so notebook libraries
 * are kept separate from the Kotlin plugin's own `.kts` libraries (scope "Kotlin script").
 */
internal const val KOTLIN_NOTEBOOK_LIBRARY_SCOPE: String = "Kotlin Notebook"

/** Creates an id for a Kotlin Notebook library entity with the given [classes] roots. */
internal fun notebookLibraryId(classes: List<VirtualFileUrl>): KotlinScriptLibraryEntityId =
    KotlinScriptLibraryEntityId(KOTLIN_NOTEBOOK_LIBRARY_SCOPE, classes)

/**
 * Resolves an existing library entity by [libraryId] and updates it,
 * or creates a new entity with the given [sources] otherwise.
 */
internal fun MutableEntityStorage.addOrUpdateLibraryEntity(
    libraryId: KotlinScriptLibraryEntityId,
    sources: Collection<VirtualFileUrl>,
    usedInScripts: Collection<VirtualFileUrl>,
    updateAction: KotlinScriptLibraryEntityBuilder.() -> Unit = {},
) {
    val existingLibrary = resolve(libraryId)
    if (existingLibrary == null) {
        this addEntity KotlinScriptLibraryEntity(libraryId.scope, libraryId.classes, usedInScripts.toSet(), KotlinNotebookScriptEntitySource) {
            this.sources += sources
        }
    } else {
        modifyKotlinScriptLibraryEntity(existingLibrary) {
            this.usedInScripts += usedInScripts
            updateAction()
        }
    }
}