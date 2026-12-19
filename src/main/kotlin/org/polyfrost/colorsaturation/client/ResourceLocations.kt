package org.polyfrost.colorsaturation.client

//~ if >=1.21.11 'ResourceLocation' -> 'Identifier' {
import net.minecraft.resources.Identifier

//? if >1.8.9 {
fun location(namespace: String, path: String): Identifier = Identifier.fromNamespaceAndPath(namespace, path)
//?} else
//fun location(namespace: String, path: String): Identifier = Identifier(namespace, path)
//~}
