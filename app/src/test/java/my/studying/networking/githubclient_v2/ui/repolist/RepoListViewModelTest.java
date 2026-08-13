package my.studying.networking.githubclient_v2.ui.repolist;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.arch.core.executor.TaskExecutor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoListViewModelTest {

    private FakeGitHubRepository fakeRepository;
    private RepoListViewModel viewModel;

    static class FakeGitHubRepository extends GitHubRepository {
        String lastOrg;
        RepoCallback<List<Repository>> lastCallback;

        public FakeGitHubRepository() {
            super(null);
        }

        @Override
        public void listOrgRepos(String org, RepoCallback<List<Repository>> callback) {
            this.lastOrg = org;
            this.lastCallback = callback;
        }
    }

    @Before
    public void setUp() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override
            public void executeOnDiskIO(Runnable runnable) {
                runnable.run();
            }

            @Override
            public void postToMainThread(Runnable runnable) {
                runnable.run();
            }

            @Override
            public boolean isMainThread() {
                return true;
            }
        });
        fakeRepository = new FakeGitHubRepository();
        viewModel = new RepoListViewModel(fakeRepository);
    }

    @After
    public void tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null);
    }

    @Test
    public void searchOrg_emptyOrNull_emitsErrorResource() {
        viewModel.searchOrg("");
        Resource<List<Repository>> resource = viewModel.getRepos().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);

        viewModel.searchOrg(null);
        resource = viewModel.getRepos().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);
    }

    @Test
    public void searchOrg_success_emitsSuccessResource() {
        String org = "octocat";
        List<Repository> dummyList = new ArrayList<>();

        viewModel.searchOrg(org);

        Resource<List<Repository>> loadingResource = viewModel.getRepos().getValue();
        assertNotNull(loadingResource);
        assertEquals(Resource.Status.LOADING, loadingResource.status);

        assertEquals(org, fakeRepository.lastOrg);
        assertNotNull(fakeRepository.lastCallback);

        fakeRepository.lastCallback.onSuccess(dummyList);

        Resource<List<Repository>> successResource = viewModel.getRepos().getValue();
        assertNotNull(successResource);
        assertEquals(Resource.Status.SUCCESS, successResource.status);
        assertEquals(dummyList, successResource.data);
    }

    @Test
    public void searchOrg_error_emitsErrorResource() {
        String org = "octocat";

        viewModel.searchOrg(org);

        assertEquals(org, fakeRepository.lastOrg);
        assertNotNull(fakeRepository.lastCallback);

        fakeRepository.lastCallback.onError(new Exception("Network error"));

        Resource<List<Repository>> errorResource = viewModel.getRepos().getValue();
        assertNotNull(errorResource);
        assertEquals(Resource.Status.ERROR, errorResource.status);
        assertEquals(org, errorResource.message);
    }
}
