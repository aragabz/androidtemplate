package com.aragabz.androidtemplate.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// Monochrome palette. Every role is a neutral gray except `error`, the one accent kept so
// failures and destructive actions stay recognisable. Swap these values to rebrand the app.

val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val Transparent = Color(0x00000000)

private val Neutral4 = Color(0xFF0A0A0A)
private val Neutral5 = Color(0xFF0D0D0D)
private val Neutral7 = Color(0xFF111111)
private val Neutral8 = Color(0xFF141414)
private val Neutral10 = Color(0xFF1A1A1A)
private val Neutral11 = Color(0xFF1C1C1C)
private val Neutral12 = Color(0xFF1F1F1F)
private val Neutral15 = Color(0xFF262626)
private val Neutral18 = Color(0xFF2E2E2E)
private val Neutral30 = Color(0xFF4D4D4D)
private val Neutral36 = Color(0xFF5C5C5C)
private val Neutral42 = Color(0xFF6B6B6B)
private val Neutral54 = Color(0xFF8A8A8A)
private val Neutral64 = Color(0xFFA3A3A3)
private val Neutral74 = Color(0xFFBDBDBD)
private val Neutral88 = Color(0xFFE0E0E0)
private val Neutral90 = Color(0xFFE5E5E5)
private val Neutral91 = Color(0xFFE8E8E8)
private val Neutral93 = Color(0xFFEDEDED)
private val Neutral94 = Color(0xFFEFEFEF)
private val Neutral95 = Color(0xFFF2F2F2)
private val Neutral96 = Color(0xFFF5F5F5)
private val Neutral98 = Color(0xFFFAFAFA)

// Light Theme Colors
val PrimaryLight = Black
val OnPrimaryLight = White
val PrimaryContainerLight = Neutral93
val OnPrimaryContainerLight = Black

val SecondaryLight = Neutral30
val OnSecondaryLight = White
val SecondaryContainerLight = Neutral90
val OnSecondaryContainerLight = Neutral7

val TertiaryLight = Neutral15
val OnTertiaryLight = White
val TertiaryContainerLight = Neutral95
val OnTertiaryContainerLight = Neutral7

val BackgroundLight = White
val OnBackgroundLight = Neutral4
val SurfaceLight = White
val OnSurfaceLight = Neutral4
val SurfaceVariantLight = Neutral96
val OnSurfaceVariantLight = Neutral36

val SurfaceContainerLowestLight = White
val SurfaceContainerLowLight = Neutral98
val SurfaceContainerLight = Neutral96
val SurfaceContainerHighLight = Neutral94
val SurfaceContainerHighestLight = Neutral91
val SurfaceDimLight = Neutral91
val SurfaceBrightLight = White

val InverseSurfaceLight = Neutral4
val InverseOnSurfaceLight = Neutral96
val InversePrimaryLight = White

val ErrorLight = Color(0xFFB3261E)
val OnErrorLight = White
val ErrorContainerLight = Color(0xFFF9DEDC)
val OnErrorContainerLight = Color(0xFF410E0B)

val OutlineLight = Neutral54
val OutlineVariantLight = Neutral90

// Dark Theme Colors
val PrimaryDark = White
val OnPrimaryDark = Black
val PrimaryContainerDark = Neutral15
val OnPrimaryContainerDark = White

val SecondaryDark = Neutral74
val OnSecondaryDark = Black
val SecondaryContainerDark = Neutral18
val OnSecondaryContainerDark = Neutral93

val TertiaryDark = Neutral88
val OnTertiaryDark = Black
val TertiaryContainerDark = Neutral12
val OnTertiaryContainerDark = Neutral93

val BackgroundDark = Black
val OnBackgroundDark = Neutral96
val SurfaceDark = Black
val OnSurfaceDark = Neutral96
val SurfaceVariantDark = Neutral10
val OnSurfaceVariantDark = Neutral64

val SurfaceContainerLowestDark = Black
val SurfaceContainerLowDark = Neutral5
val SurfaceContainerDark = Neutral8
val SurfaceContainerHighDark = Neutral11
val SurfaceContainerHighestDark = Neutral15
val SurfaceDimDark = Black
val SurfaceBrightDark = Neutral15

val InverseSurfaceDark = Neutral96
val InverseOnSurfaceDark = Neutral4
val InversePrimaryDark = Black

val ErrorDark = Color(0xFFF2B8B5)
val OnErrorDark = Color(0xFF601410)
val ErrorContainerDark = Color(0xFF8C1D18)
val OnErrorContainerDark = Color(0xFFF9DEDC)

val OutlineDark = Neutral42
val OutlineVariantDark = Neutral15

// Semantic Colors: monochrome too. Pair them with an icon or text, never color alone.
val SuccessLight = Black
val OnSuccessLight = White
val SuccessContainerLight = Neutral93
val OnSuccessContainerLight = Black

val WarningLight = Neutral30
val OnWarningLight = White
val WarningContainerLight = Neutral90
val OnWarningContainerLight = Neutral7

val InfoLight = Neutral15
val OnInfoLight = White
val InfoContainerLight = Neutral95
val OnInfoContainerLight = Neutral7

val SuccessDark = White
val OnSuccessDark = Black
val SuccessContainerDark = Neutral15
val OnSuccessContainerDark = White

val WarningDark = Neutral74
val OnWarningDark = Black
val WarningContainerDark = Neutral18
val OnWarningContainerDark = Neutral93

val InfoDark = Neutral88
val OnInfoDark = Black
val InfoContainerDark = Neutral12
val OnInfoContainerDark = Neutral93
