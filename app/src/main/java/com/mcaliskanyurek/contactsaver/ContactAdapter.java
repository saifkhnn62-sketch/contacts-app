package com.mcaliskanyurek.contactsaver;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.VH> {

    private List<Contact> items;
    private final Context ctx;

    public ContactAdapter(Context ctx, List<Contact> items) {
        this.ctx = ctx;
        this.items = items;
    }

    public void updateList(List<Contact> newItems){
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        final Contact c = items.get(position);
        holder.name.setText(c.getName());
        holder.phone.setText(c.getNumber());

        // set avatar initials
        String initials = "";
        if (c.getName() != null && !c.getName().isEmpty()) {
            String[] parts = c.getName().split(" ");
            if (parts.length >= 2) {
                initials = ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
            } else {
                initials = ("" + parts[0].charAt(0)).toUpperCase();
            }
        }
        holder.avatar.setText(initials);

        // color avatar background deterministically from name
        int color = pickColorForName(c.getName());
        GradientDrawable bg = (GradientDrawable) holder.avatar.getBackground();
        bg.setColor(ContextCompat.getColor(ctx, color));

        holder.itemView.setOnClickListener(v -> {
            // Launch ContactEditActivity for result
            Intent i = new Intent(ctx, ContactEditActivity.class);
            i.putExtra(ContactEditActivity.EXTRA_INDEX, position);
            i.putExtra(ContactEditActivity.EXTRA_NAME, c.getName());
            i.putExtra(ContactEditActivity.EXTRA_PHONE, c.getNumber());
            ((Activity) ctx).startActivityForResult(i, 1000);
        });

        ImageButton btnCall = holder.callButton;
        btnCall.setOnClickListener(v -> {
            String number = c.getNumber();
            if (number != null && !number.isEmpty()) {
                Intent t = new Intent(Intent.ACTION_DIAL);
                t.setData(Uri.parse("tel:" + number));
                ctx.startActivity(t);
            }
        });
    }

    private int pickColorForName(String name){
        if(name==null || name.isEmpty()) return R.color.avatar_4;
        int hash = Math.abs(name.hashCode());
        int idx = hash % 8 + 1; // 1..8
        switch(idx){
            case 1: return R.color.avatar_1;
            case 2: return R.color.avatar_2;
            case 3: return R.color.avatar_3;
            case 4: return R.color.avatar_4;
            case 5: return R.color.avatar_5;
            case 6: return R.color.avatar_6;
            case 7: return R.color.avatar_7;
            default: return R.color.avatar_8;
        }
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class VH extends RecyclerView.ViewHolder{
        TextView name, phone, avatar;
        ImageButton callButton;
        VH(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.avatar);
            name = itemView.findViewById(R.id.text_name);
            phone = itemView.findViewById(R.id.text_phone);
            callButton = itemView.findViewById(R.id.btn_call);
        }
    }
}
