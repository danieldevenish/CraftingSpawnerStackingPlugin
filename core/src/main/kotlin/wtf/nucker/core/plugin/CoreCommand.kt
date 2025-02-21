package wtf.nucker.core.plugin

import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.literalArgument
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor

class CoreCommand(reloadFunctions: List<() -> Unit>, subCommands: Map<String, Argument<*>.() -> Unit>) {
	init {
		commandTree("fabricate") {
			anyExecutor { sender, _ ->
				sender.sendMessage(Component.text("Custom Crafting & Custom Spawners developed by Nucker", NamedTextColor.GREEN))
			}
			literalArgument("reload") {
				withPermission("customcore.reload")
				anyExecutor { sender, _ ->
					reloadFunctions.forEach {
						it()
					}
					sender.sendMessage(Component.text("Plugins reloaded.", NamedTextColor.GREEN))
				}
			}
			subCommands.forEach { (name, executable) ->
				literalArgument(name, block = executable)
			}
		}
	}
}