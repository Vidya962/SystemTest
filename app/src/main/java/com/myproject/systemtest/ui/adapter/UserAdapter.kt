package com.myproject.systemtest.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.myproject.systemtest.R
import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.databinding.ItemUserBinding

class UserAdapter(
    private val onFavoriteClicked: (User) -> Unit,
    private val onItemClicked: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding, onFavoriteClicked, onItemClicked)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class UserViewHolder(
        private val binding: ItemUserBinding,
        private val onFavoriteClicked: (User) -> Unit,
        private val onItemClicked: (User) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.tvName.text = binding.root.context.getString(R.string.label_name, user.name)
            binding.tvEmail.text = binding.root.context.getString(R.string.label_email, user.email)
            binding.tvUsername.text = binding.root.context.getString(R.string.label_username, user.username)
            binding.tvPhone.text = binding.root.context.getString(R.string.label_phone, user.phone)
            binding.tvViewed.text = if (user.viewedAt > 0L) {
                binding.root.context.getString(R.string.recently_viewed)
            } else {
                ""
            }

            binding.btnFavorite.text = if (user.isFavorite) {
                binding.root.context.getString(R.string.unfavorite)
            } else {
                binding.root.context.getString(R.string.favorite)
            }

            binding.btnFavorite.setOnClickListener { onFavoriteClicked(user) }
            binding.root.setOnClickListener { onItemClicked(user) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User, newItem: User): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: User, newItem: User): Boolean = oldItem == newItem
        }
    }
}
