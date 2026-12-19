/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.main.control_editor

import com.movtery.layer_controller.event.ClickEvent
import com.movtery.layer_controller.observable.ObservableButtonStyle
import com.movtery.layer_controller.observable.ObservableClickEventsProvider
import com.movtery.layer_controller.observable.ObservableControlLayer
import com.movtery.layer_controller.observable.ObservableJoystickStyle
import com.movtery.layer_controller.observable.ObservableTranslatableString
import com.movtery.layer_controller.observable.ObservableWidget
import com.movtery.zalithlauncher.game.control.CabinetStyleItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.edit_widget.SelectedWidgetData
import com.movtery.zalithlauncher.ui.screens.main.control_editor.style_cabinet.OpenCabinetSource


sealed interface EditorOperation {

    data object None : EditorOperation


    data object SelectButton : EditorOperation


    data class EditLayer(val layer: ObservableControlLayer) : EditorOperation


    data class DeleteLayer(val layer: ObservableControlLayer) : EditorOperation


    data object OpenStyleList : EditorOperation


    data object CreateStyle : EditorOperation


    data class EditButtonStyle(val style: ObservableButtonStyle) : EditorOperation


    data class DeleteButtonStyle(val style: ObservableButtonStyle) : EditorOperation


    data class EditJoystickStyle(val style: ObservableJoystickStyle) : EditorOperation


    data class DeleteJoystickStyle(val style: ObservableJoystickStyle) : EditorOperation


    data object OpenJoystickStyleList : EditorOperation


    data object CreateJoystickStyle : EditorOperation


    data class OpenStyleCabinet(val source: OpenCabinetSource) : EditorOperation


    data class FavoriteButtonStyleConflict(val style: ObservableButtonStyle) : EditorOperation


    data class FavoriteJoystickStyleConflict(val style: ObservableJoystickStyle) : EditorOperation


    data class AddToLayoutButtonStyleConflict(
        val item: CabinetStyleItem.Button,
        val source: OpenCabinetSource
    ) : EditorOperation


    data class AddToLayoutJoystickStyleConflict(
        val item: CabinetStyleItem.Joystick,
        val source: OpenCabinetSource
    ) : EditorOperation


    data class EditCabinetButtonStyle(
        val item: CabinetStyleItem.Button,
        val source: OpenCabinetSource
    ) : EditorOperation


    data class EditCabinetJoystickStyle(
        val item: CabinetStyleItem.Joystick,
        val source: OpenCabinetSource
    ) : EditorOperation


    data object Saving : EditorOperation


    data class SaveFailed(val error: Throwable) : EditorOperation
}


sealed interface EditorWidgetOperation {

    data object None : EditorWidgetOperation


    data class CloneButton(
        val data: ObservableWidget,
        val layer: ObservableControlLayer
    ) : EditorWidgetOperation


    data class DeleteButton(
        val data: ObservableWidget,
        val layer: ObservableControlLayer
    ) : EditorWidgetOperation


    data class EditWidgetText(val string: ObservableTranslatableString) : EditorWidgetOperation


    data class SwitchLayersVisibility(
        val data: ObservableClickEventsProvider,
        val type: ClickEvent.Type
    ) : EditorWidgetOperation


    data class SendText(val data: ObservableClickEventsProvider) : EditorWidgetOperation
}


sealed interface EditorWarningOperation {

    data object None : EditorWarningOperation

    data object WarningNoLayers : EditorWarningOperation

    data object WarningNoSelectLayer : EditorWarningOperation
}
