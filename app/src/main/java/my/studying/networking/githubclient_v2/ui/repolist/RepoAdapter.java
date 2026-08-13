package my.studying.networking.githubclient_v2.ui.repolist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import my.studying.networking.githubclient_v2.R;
import my.studying.networking.githubclient_v2.data.model.Repository;

public class RepoAdapter extends ListAdapter<Repository, RepoAdapter.RepoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Repository repository);
    }

    private final OnItemClickListener listener;

    private static final DiffUtil.ItemCallback<Repository> DIFF_CALLBACK = new DiffUtil.ItemCallback<Repository>() {
        @Override
        public boolean areItemsTheSame(@NonNull Repository oldItem, @NonNull Repository newItem) {
            return oldItem.getFullName() != null && oldItem.getFullName().equals(newItem.getFullName());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Repository oldItem, @NonNull Repository newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                    (oldItem.getDescription() == null ? newItem.getDescription() == null : oldItem.getDescription().equals(newItem.getDescription()));
        }
    };

    public RepoAdapter(OnItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public RepoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_repository, parent, false);
        return new RepoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RepoViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class RepoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRepoName;
        private final TextView tvRepoDescription;

        RepoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRepoName = itemView.findViewById(R.id.tv_repo_name);
            tvRepoDescription = itemView.findViewById(R.id.tv_repo_description);
        }

        void bind(Repository repo, OnItemClickListener listener) {
            tvRepoName.setText(repo.getName());
            String desc = repo.getDescription();
            if (desc == null || desc.trim().isEmpty()) {
                tvRepoDescription.setText(R.string.no_description);
            } else {
                tvRepoDescription.setText(desc);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(repo);
                }
            });
        }
    }
}
