package com.evelolvetech.momproj.shared.language.domain

import java.util.Locale

fun Language.toLocale(): Locale = Locale(this.localeIdentifier)