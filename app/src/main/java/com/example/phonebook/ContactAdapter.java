package com.example.phonebook;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phonebook.data.Contact;
import com.example.phonebook.data.ImageStore;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * Адаптер списка контактов для RecyclerView.
 * Каждая карточка показывает аватар (или инициалы), имя, телефон, email и telegram.
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    /** Обработчик нажатия на карточку контакта. */
    public interface OnContactClickListener {
        void onContactClick(Contact contact);
    }

    /** Размер кэша декодированных аватаров (в количестве изображений). */
    private static final int AVATAR_CACHE_SIZE = 24;

    private final List<Contact> contacts = new ArrayList<>();
    private final OnContactClickListener listener;
    private final int[] avatarColors;
    private final LruCache<String, Bitmap> avatarCache = new LruCache<>(AVATAR_CACHE_SIZE);

    public ContactAdapter(@NonNull Context context, @NonNull OnContactClickListener listener) {
        this.listener = listener;
        this.avatarColors = context.getResources().getIntArray(R.array.avatar_colors);
    }

    /** Полностью обновляет содержимое списка. */
    public void setContacts(@NonNull List<Contact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);

        holder.name.setText(contact.getName());
        bindRow(holder.rowPhone, holder.phone, contact.getPhone());
        bindRow(holder.rowEmail, holder.email, contact.getEmail());
        bindRow(holder.rowTelegram, holder.telegram, contact.getTelegram());
        bindAvatar(holder, contact);

        holder.card.setOnClickListener(v -> listener.onContactClick(contact));
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    /** Скрывает строку, если значение поля не заполнено. */
    private void bindRow(@NonNull LinearLayout row, @NonNull TextView textView, String value) {
        if (value == null || value.trim().isEmpty()) {
            row.setVisibility(View.GONE);
        } else {
            row.setVisibility(View.VISIBLE);
            textView.setText(value.trim());
        }
    }

    /** Показывает фото-аватар, а если его нет — круг с инициалами. */
    private void bindAvatar(@NonNull ViewHolder holder, @NonNull Contact contact) {
        String path = contact.getAvatarPath();
        Bitmap bitmap = null;
        if (path != null) {
            bitmap = avatarCache.get(path);
            if (bitmap == null) {
                bitmap = ImageStore.load(path, 192);
                if (bitmap != null) {
                    avatarCache.put(path, bitmap);
                }
            }
        }

        if (bitmap != null) {
            holder.initials.setVisibility(View.GONE);
            holder.image.setVisibility(View.VISIBLE);
            holder.image.setImageBitmap(bitmap);
        } else {
            holder.image.setVisibility(View.GONE);
            holder.image.setImageDrawable(null);
            holder.initials.setVisibility(View.VISIBLE);
            holder.initials.setText(contact.getInitials());
            GradientDrawable background = (GradientDrawable) holder.initials.getBackground().mutate();
            int index = Math.abs(contact.getName().hashCode() % avatarColors.length);
            background.setColor(avatarColors[index]);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final com.google.android.material.card.MaterialCardView card;
        final TextView name;
        final LinearLayout rowPhone;
        final TextView phone;
        final LinearLayout rowEmail;
        final TextView email;
        final LinearLayout rowTelegram;
        final TextView telegram;
        final TextView initials;
        final ShapeableImageView image;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card);
            name = itemView.findViewById(R.id.contactName);
            rowPhone = itemView.findViewById(R.id.rowPhone);
            phone = itemView.findViewById(R.id.contactPhone);
            rowEmail = itemView.findViewById(R.id.rowEmail);
            email = itemView.findViewById(R.id.contactEmail);
            rowTelegram = itemView.findViewById(R.id.rowTelegram);
            telegram = itemView.findViewById(R.id.contactTelegram);
            initials = itemView.findViewById(R.id.avatarInitials);
            image = itemView.findViewById(R.id.avatarImage);
        }
    }
}
