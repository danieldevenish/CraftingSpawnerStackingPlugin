package wtf.nucker.core.config.adapter

import org.spongepowered.configurate.serialize.TypeSerializer
import org.spongepowered.configurate.serialize.TypeSerializerCollection

interface Adapter<T>: TypeSerializer<T> {
	val type: Class<T>
}

fun <T> TypeSerializerCollection.Builder.registerAdapter(adapter: Adapter<T>): TypeSerializerCollection.Builder {
	this.register(adapter.type, adapter)
	return this
}