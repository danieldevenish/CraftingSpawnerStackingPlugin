import net.minecrell.pluginyml.paper.PaperPluginDescription


plugins {
    id("convention.paper-plugin")
}

paper {
    name = "CustomStacking"
    main = "wtf.nucker.customstacking.CustomStacking"
    version = getVersion().toString()
    serverDependencies {
        register("PlaceholderAPI") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
        register("eco") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
    }
}