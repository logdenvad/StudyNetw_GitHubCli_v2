package my.studying.networking.githubclient_v2.ui.repolist;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.List;
import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoListViewModel extends ViewModel {
    private final GitHubRepository repository;
    private final MutableLiveData<Resource<List<Repository>>> repos = new MutableLiveData<>();

    public RepoListViewModel() {
        this.repository = new GitHubRepository();
    }

    public RepoListViewModel(GitHubRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<List<Repository>>> getRepos() {
        return repos;
    }

    public void searchOrg(String orgName) {
        String query = orgName != null ? orgName : "";
        if (query.trim().isEmpty()) {
            repos.setValue(Resource.error(query, null));
            return;
        }
        repos.setValue(Resource.loading(null));
        repository.listOrgRepos(query.trim(), new RepoCallback<List<Repository>>() {
            @Override
            public void onSuccess(List<Repository> result) {
                repos.setValue(Resource.success(result));
            }

            @Override
            public void onError(Throwable throwable) {
                repos.setValue(Resource.error(query, null));
            }
        });
    }
}
