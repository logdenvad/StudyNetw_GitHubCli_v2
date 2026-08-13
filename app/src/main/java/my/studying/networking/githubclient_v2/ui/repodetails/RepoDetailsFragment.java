package my.studying.networking.githubclient_v2.ui.repodetails;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import my.studying.networking.githubclient_v2.R;
import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoDetailsFragment extends Fragment {

    private RepoDetailsViewModel viewModel;
    private String orgName;
    private String repoName;

    private ProgressBar pbLoading;
    private TextView tvName;
    private TextView tvDescription;
    private TextView tvForks;
    private TextView tvWatchers;
    private TextView tvOpenIssues;
    private LinearLayout rowParent;
    private TextView tvParentFullName;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orgName = getArguments().getString("orgName");
            repoName = getArguments().getString("repoName");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_repo_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RepoDetailsViewModel.class);

        pbLoading = view.findViewById(R.id.pb_loading);
        tvName = view.findViewById(R.id.tv_name);
        tvDescription = view.findViewById(R.id.tv_description);
        tvForks = view.findViewById(R.id.tv_forks);
        tvWatchers = view.findViewById(R.id.tv_watchers);
        tvOpenIssues = view.findViewById(R.id.tv_open_issues);
        rowParent = view.findViewById(R.id.row_parent);
        tvParentFullName = view.findViewById(R.id.tv_parent_full_name);

        observeState();

        if (orgName != null && repoName != null) {
            viewModel.loadRepoDetails(orgName, repoName);
        }
    }

    private void observeState() {
        viewModel.getRepoDetails().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }

            if (resource.getStatus() == Resource.Status.LOADING) {
                pbLoading.setVisibility(View.VISIBLE);
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                pbLoading.setVisibility(View.GONE);
                Repository repo = resource.getData();
                if (repo != null) {
                    tvName.setText(repo.getName());
                    String desc = repo.getDescription();
                    if (desc == null || desc.trim().isEmpty()) {
                        tvDescription.setText(R.string.no_description);
                    } else {
                        tvDescription.setText(desc);
                    }
                    tvForks.setText(getString(R.string.label_forks, repo.getForksCount()));
                    tvWatchers.setText(getString(R.string.label_watchers, repo.getWatchersCount()));
                    tvOpenIssues.setText(getString(R.string.label_open_issues, repo.getOpenIssuesCount()));

                    if (repo.isFork()) {
                        rowParent.setVisibility(View.VISIBLE);
                        if (repo.getParent() != null) {
                            tvParentFullName.setText(repo.getParent().getFullName());
                        } else {
                            tvParentFullName.setText("");
                        }
                    } else {
                        rowParent.setVisibility(View.GONE);
                    }
                }
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                pbLoading.setVisibility(View.GONE);
            }
        });
    }
}
