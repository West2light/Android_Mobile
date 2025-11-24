package com.example.week9_ex3_chplay

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.ImageView
import android.widget.TextView

class MainActivity : AppCompatActivity() {
    
    // Data class for app items
    data class AppItem(
        val name: String,
        val iconResId: Int,
        val categories: String = "",
        val rating: String = "",
        val size: String = ""
    )
    
    // Data class for category items
    data class CategoryItem(
        val title: String,
        val apps: List<AppItem>,
        val showArrow: Boolean = true
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recycler_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupRecyclerView()
    }
    
    private fun setupRecyclerView() {
        val mainRecycler = findViewById<RecyclerView>(R.id.recycler_main)
        
        // Prepare category data
        val categories = listOf(
            // Suggested for you - Vertical list
            CategoryItem(
                title = "Sponsored • Suggested for you",
                apps = listOf(
                    AppItem("Mech Assemble: Zombie Swarm", R.drawable.capcut, 
                        "Action • Role Playing • Roguelike • Zombie", "4.8", "624 MB"),
                    AppItem("MU: Hồng Hoả Đao", R.drawable.discord, 
                        "Role Playing", "4.8", "339 MB"),
                    AppItem("War Inc: Rising", R.drawable.fblite, 
                        "Strategy • Tower defense", "4.9", "231 MB"),
                    AppItem("TikTok - Make Your Day", R.drawable.tiktok, 
                        "Entertainment • Video Players", "4.5", "150 MB"),
                    AppItem("Instagram", R.drawable.instagram, 
                        "Social • Photo & Video", "4.6", "120 MB"),
                    AppItem("WhatsApp Messenger", R.drawable.whatsapp, 
                        "Communication", "4.7", "80 MB")
                ),
                showArrow = false
            ),
            // Recommended for you - Horizontal list
            CategoryItem(
                title = "Recommended for you",
                apps = listOf(
                    AppItem("Suno - AI Music & Songs", R.drawable.shoppee),
                    AppItem("Claude by Anthropic", R.drawable.linked),
                    AppItem("DramaBox - Short Drama", R.drawable.thread),
                    AppItem("Zalo", R.drawable.zalo),
                    AppItem("Shopee", R.drawable.shoppee),
                    AppItem("TV360", R.drawable.tv360),
                    AppItem("VNID", R.drawable.vnid),
                    AppItem("CapCut", R.drawable.capcut)
                )
            ),
            // Top Apps - Horizontal list
            CategoryItem(
                title = "Top Apps",
                apps = listOf(
                    AppItem("TikTok", R.drawable.tiktok),
                    AppItem("Instagram", R.drawable.instagram),
                    AppItem("WhatsApp", R.drawable.whatsapp),
                    AppItem("Zalo", R.drawable.zalo),
                    AppItem("Discord", R.drawable.discord),
                    AppItem("CapCut", R.drawable.capcut)
                )
            ),
            // Social Media - Horizontal list
            CategoryItem(
                title = "Social Media",
                apps = listOf(
                    AppItem("Facebook Lite", R.drawable.fblite),
                    AppItem("Instagram", R.drawable.instagram),
                    AppItem("Threads", R.drawable.thread),
                    AppItem("LinkedIn", R.drawable.linked),
                    AppItem("Zalo", R.drawable.zalo)
                )
            )
        )
        
        mainRecycler.layoutManager = LinearLayoutManager(this)
        mainRecycler.adapter = CategoryAdapter(categories)
    }
    
    // Category Adapter - Contains nested RecyclerView
    inner class CategoryAdapter(private val categories: List<CategoryItem>) : 
        RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {
        
        inner class CategoryViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
            val categoryTitle: TextView = view.findViewById(R.id.tvCategoryTitle)
            val arrowIcon: ImageView = view.findViewById(R.id.ivArrow)
            val appsRecycler: RecyclerView = view.findViewById(R.id.rvApps)
        }
        
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): CategoryViewHolder {
            val view = layoutInflater.inflate(R.layout.item_category, parent, false)
            return CategoryViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
            val category = categories[position]
            holder.categoryTitle.text = category.title
            
            // Show/hide arrow
            holder.arrowIcon.visibility = if (category.showArrow) View.VISIBLE else View.GONE
            
            // Setup nested RecyclerView
            val isVertical = position == 0 // First category is vertical (Suggested for you)
            if (isVertical) {
                holder.appsRecycler.layoutManager = LinearLayoutManager(holder.view.context)
                holder.appsRecycler.adapter = VerticalAppAdapter(category.apps)
            } else {
                holder.appsRecycler.layoutManager = LinearLayoutManager(
                    holder.view.context, 
                    LinearLayoutManager.HORIZONTAL, 
                    false
                )
                holder.appsRecycler.adapter = HorizontalAppAdapter(category.apps)
            }
        }
        
        override fun getItemCount() = categories.size
    }
    
    // Vertical Adapter
    inner class VerticalAppAdapter(private val apps: List<AppItem>) : 
        RecyclerView.Adapter<VerticalAppAdapter.ViewHolder>() {
        
        inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.app_icon)
            val name: TextView = view.findViewById(R.id.app_name)
            val categories: TextView = view.findViewById(R.id.app_categories)
            val rating: TextView = view.findViewById(R.id.app_rating)
            val size: TextView = view.findViewById(R.id.app_size)
        }
        
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_app_vertical, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val app = apps[position]
            holder.icon.setImageResource(app.iconResId)
            holder.name.text = app.name
            holder.categories.text = app.categories
            holder.rating.text = app.rating
            holder.size.text = app.size
        }
        
        override fun getItemCount() = apps.size
    }
    
    // Horizontal Adapter
    inner class HorizontalAppAdapter(private val apps: List<AppItem>) : 
        RecyclerView.Adapter<HorizontalAppAdapter.ViewHolder>() {
        
        inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.app_icon)
            val name: TextView = view.findViewById(R.id.app_name)
        }
        
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_app_horizontial, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val app = apps[position]
            holder.icon.setImageResource(app.iconResId)
            holder.name.text = app.name
        }
        
        override fun getItemCount() = apps.size
    }
}