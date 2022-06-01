package com.arena.kotlin


class BonusDataModel {

    private var isExpanded = false
    private var title: String? = null
    private var rating: String? = null
    private var year: String? = null
    private var plot: String? = null
    private var expanded = false

    constructor(title: String) {
        this.title = title
    }

    constructor(title: String, pname: String, pprice: String) {
        this.title = title
        this.rating = pname
        this.year = pprice
    }

    constructor(title: String, rating: String) {
        this.title = title
        this.rating = rating

    }

     constructor(title: String, rating: String, year: String, plot: String) {
        this.title = title
        this.rating = rating
        this.year = year
        this.plot = plot
        expanded = false
    }

    fun getTitle(): String? {
        return title
    }

    fun setTitle(title: String) {
        this.title = title
    }

    fun getPPrice(): String? {
        return rating
    }

    fun setRating(rating: String) {
        this.rating = rating
    }

    fun getPName(): String? {
        return year
    }

    fun setYear(year: String) {
        this.year = year
    }

    fun getPlot(): String? {
        return plot
    }

    fun setPlot(plot: String) {
        this.plot = plot
    }

    fun isExpanded(): Boolean {
        return expanded
    }

    fun setExpanded(expanded: Boolean) {
        this.expanded = expanded
    }

    override fun toString(): String {
        return "BonusDataModel{" +
                "title='" + title + '\'' +
                ", rating='" + rating + '\'' +
                ", year='" + year + '\'' +
                ", plot='" + plot + '\'' +
                ", expanded=" + isExpanded +
                '}'
    }
}
