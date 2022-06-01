package com.arena.kotlin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.arena.smc.sales.R

class BonusDataAdapter(bonusDataList: List<BonusDataModel>) :
    RecyclerView.Adapter<BonusDataAdapter.BonusDataVH>() {
    var bonusDataList: List<BonusDataModel>

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BonusDataVH {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.view_row, parent, false)
        return BonusDataVH(view)
    }

    override fun onBindViewHolder(holder: BonusDataVH, position: Int) {
        val bDataList: BonusDataModel = bonusDataList[position]
        holder.titleTextView.text = bDataList.getTitle()
        holder.pNameTextView?.text = bDataList.getPName()
        holder.pPriceTextView?.text = bDataList.getPPrice()

        // holder.plotTextView.setText(bDataList.getPlot())

        val isExpanded: Boolean = bonusDataList[position].isExpanded()
        holder.expandableLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE

        when (position) {
            in 0..5 -> {
                holder.motherLinearLayout.setBackgroundColor(Color.parseColor("#d1d2e3"))
                //holder.motherLinearLayout.setBackgroundResource(R.drawable.card_background)
                holder.cardView.setBackgroundColor(Color.parseColor("#d1d2e3"))

            }
            in 6..11 -> {
                holder.motherLinearLayout.setBackgroundColor(Color.parseColor("#9a9cb5"))
                holder.cardView.setBackgroundColor(Color.parseColor("#9a9cb5"))

            }
            else -> {
                holder.motherLinearLayout.setBackgroundColor(Color.parseColor("#d1d2e3"))
                holder.cardView.setBackgroundColor(Color.parseColor("#d1d2e3"))
            }
        }

        if (!bDataList.getTitle().isNullOrEmpty()){
           // holder.viewLayoutT.visibility =View.VISIBLE
        }

        /*if (bDataList.getPName().isNullOrEmpty()) {
            holder.constIdLayout.setBackgroundColor(Color.parseColor("#E4E5EF"))
            holder.titleTextView.setTextColor(Color.parseColor("#000000"))
        } else {
            holder.constIdLayout.setBackgroundColor(Color.parseColor("#3337a8"))
        }*/

        /* if (bonusDataList[position].equals(0)){
             holder.constIdLayout.setBackgroundColor(Color.parseColor("#E4E5EF"))
         }*/


        if (position==0 || position==5 ||  position==6 || position==11 || position==12 || position==17 || position==18){
            holder.viewLayoutT.visibility =View.VISIBLE
        }
    }
    override fun getItemCount(): Int {
        return bonusDataList.size
    }

    inner class BonusDataVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var expandableLayout: ConstraintLayout
        var constIdLayout: ConstraintLayout
        var motherLinearLayout: LinearLayout
        var viewLayout: View
        var viewLayoutT: View
        var cardView: CardView
        var titleTextView: TextView
        var pNameTextView: TextView?
        var pPriceTextView: TextView?
        // var plotTextView: TextView

        init {

            titleTextView = itemView.findViewById(R.id.titleTextView)
            pNameTextView = itemView.findViewById(R.id.productName_)
            pPriceTextView = itemView.findViewById(R.id.productPrice_)
            // plotTextView = itemView.findViewById(R.id.plotTextView)
            expandableLayout = itemView.findViewById(R.id.expandableLayout)
            constIdLayout = itemView.findViewById(R.id.constId)
            motherLinearLayout = itemView.findViewById(R.id.motherLinearLayout)
            viewLayout = itemView.findViewById(R.id.viewHeadBelow)
            viewLayoutT = itemView.findViewById(R.id.viewTitleBelow)
            cardView = itemView.findViewById(R.id.cardId)

            titleTextView.setOnClickListener {
                val bonusDataVH: BonusDataModel = bonusDataList[adapterPosition]
                bonusDataVH.setExpanded(!bonusDataVH.isExpanded())
                notifyItemChanged(adapterPosition)
            }
        }
    }

    companion object {
        private const val TAG = "MovieAdapter"
    }

    init {
        this.bonusDataList = bonusDataList
    }
}