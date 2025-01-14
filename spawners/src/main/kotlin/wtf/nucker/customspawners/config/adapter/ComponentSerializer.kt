package wtf.nucker.customspawners.config.adapter

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.spongepowered.configurate.serialize.ScalarSerializer
import org.spongepowered.configurate.serialize.SerializationException
import java.lang.reflect.Type
import java.util.function.Predicate


class ComponentSerializer : ScalarSerializer<Component>(Component::class.java) {

	private companion object {
		val MM = MiniMessage.miniMessage()
	}


	override fun deserialize(type: Type, obj: Any): Component {
		if (obj !is String) {
			throw SerializationException()
		}

		try {
			return MM.deserialize(obj)
		} catch (e: Exception) {
			throw SerializationException()
		}
	}

	override fun serialize(item: Component?, typeSupported: Predicate<Class<*>>?): Any {
		try {
			return MM.serialize(item!!)
		} catch (e: java.lang.Exception) {
			throw SerializationException()
		}
	}
}