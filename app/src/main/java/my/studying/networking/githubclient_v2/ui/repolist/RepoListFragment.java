package my.studying.networking.githubclient_v2.ui.repolist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Collections;
import my.studying.networking.githubclient_v2.R;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoListFragment extends Fragment {

    private RepoListViewModel viewModel;
    private RepoAdapter adapter;
    private EditText etOrgName;
    private Button btnSearch;
    private ProgressBar pbLoading;
    private RecyclerView rvRepos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_repo_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RepoListViewModel.class);

        etOrgName = view.findViewById(R.id.et_org_name);
        btnSearch = view.findViewById(R.id.btn_search);
        pbLoading = view.findViewById(R.id.pb_loading);
        rvRepos = view.findViewById(R.id.rv_repos);

        adapter = new RepoAdapter(repo -> {
            Bundle bundle = new Bundle();
            bundle.putString("orgName", etOrgName.getText().toString().trim());
            bundle.putString("repoName", repo.getName());
            Navigation.findNavController(view).navigate(R.id.action_repoList_to_repoDetails, bundle);
        });

        rvRepos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRepos.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> {
            String orgName = etOrgName.getText().toString().trim();
            if (!orgName.isEmpty()) {
                viewModel.searchOrg(orgName);
            }
        });

        observeState();
    }

    private void observeState() {
        viewModel.getRepos().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }

            if (resource.getStatus() == Resource.Status.LOADING) {
                pbLoading.setVisibility(View.VISIBLE);
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                pbLoading.setVisibility(View.GONE);
                adapter.submitList(resource.getData());
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                pbLoading.setVisibility(View.GONE);
                adapter.submitList(Collections.emptyList());
                String orgName = resource.getMessage() != null ? resource.getMessage() : etOrgName.getText().toString().trim();
                Toast.makeText(requireContext(), "No repos found for organization " + orgName, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
