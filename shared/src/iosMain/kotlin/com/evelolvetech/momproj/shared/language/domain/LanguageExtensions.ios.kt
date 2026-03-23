package com.evelolvetech.momproj.shared.language.domain

import platform.Foundation.NSLocale

fun Language.toNSLocale(): NSLocale = NSLocale(localeIdentifier = this.localeIdentifier)