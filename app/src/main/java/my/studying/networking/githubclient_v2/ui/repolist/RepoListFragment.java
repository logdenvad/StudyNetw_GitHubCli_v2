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
import my.studying.networking.githubclient_v2.R;

public class RepoListFragment extends Fragment {

    private RepoListViewModel viewModel;
    private RepoAdapter adapter;
    private EditText etOrgName;
    private Button btnSearch;
    private ProgressBar pbLoading;
    private RecyclerView rvRepos;
    private String currentOrgName = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_repo_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etOrgName = view.findViewById(R.id.et_org_name);
        btnSearch = view.findViewById(R.id.btn_search);
        pbLoading = view.findViewById(R.id.pb_loading);
        rvRepos = view.findViewById(R.id.rv_repos);

        adapter = new RepoAdapter();
        rvRepos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRepos.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(RepoListViewModel.class);

        adapter.setOnItemClickListener(repo -> {
            Bundle args = new Bundle();
            args.putString("orgName", currentOrgName);
            args.putString("repoName", repo.getName());
            Navigation.findNavController(view).navigate(R.id.action_repoList_to_repoDetails, args);
        });

        btnSearch.setOnClickListener(v -> {
            currentOrgName = etOrgName.getText().toString();
            viewModel.searchOrg(currentOrgName);
        });

        viewModel.getRepos().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    pbLoading.setVisibility(View.VISIBLE);
                    break;
                case SUCCESS:
                    pbLoading.setVisibility(View.GONE);
                    adapter.submitList(resource.data);
                    break;
                case ERROR:
                    pbLoading.setVisibility(View.GONE);
                    adapter.submitList(null);
                    String org = resource.message != null ? resource.message : currentOrgName;
                    Toast.makeText(requireContext(), "No repos found for organization " + org, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
}
