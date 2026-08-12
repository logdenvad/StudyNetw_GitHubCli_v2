package my.studying.networking.githubclient_v2.ui.repolist;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoListViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private TestGitHubRepository repository;
    private RepoListViewModel viewModel;

    @Before
    public void setUp() {
        repository = new TestGitHubRepository();
        viewModel = new RepoListViewModel(repository);
    }

    @Test
    public void searchOrg_emptyQuery_returnsError() {
        viewModel.searchOrg("");

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
        assertNull(result.data);
    }

    @Test
    public void searchOrg_nullQuery_returnsError() {
        viewModel.searchOrg(null);

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
    }

    @Test
    public void searchOrg_success_returnsSuccessWithData() {
        repository.shouldReturnError = false;
        repository.fakeRepos = Collections.singletonList(new Repository());

        viewModel.searchOrg("google");

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.status);
        assertNotNull(result.data);
        assertEquals(1, result.data.size());
    }

    @Test
    public void searchOrg_failure_returnsError() {
        repository.shouldReturnError = true;

        viewModel.searchOrg("google");

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
    }

    private static class TestGitHubRepository extends GitHubRepository {
        boolean shouldReturnError = false;
        List<Repository> fakeRepos = Collections.emptyList();

        public TestGitHubRepository() {
            super(null);
        }

        @Override
        public void listOrgRepos(String org, RepoCallback<List<Repository>> callback) {
            if (shouldReturnError) {
                callback.onError(new Exception("Network error"));
            } else {
                callback.onSuccess(fakeRepos);
            }
        }
    }
}
