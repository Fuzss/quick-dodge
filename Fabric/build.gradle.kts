plugins {
    id("fuzs.multiloader.multiloader-convention-plugins-fabric")
}

dependencies {
    modApi(sharedLibs.fabricapi.fabric)
    modApi(sharedLibs.puzzleslib.fabric)
    api(sharedLibs.playeranimationlibrary.fabric) {
        capabilities {
            requireCapability(sharedLibs.playeranimationlibrary.capability.fabric.get().module.toString())
        }
    }
}
