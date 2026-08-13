package my.studying.networking.githubclient_v2;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.ui.repolist.RepoListViewModel;
import my.studying.networking.githubclient_v2.util.Resource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

public class RepoListViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private GitHubRepository gitHubRepository;

    @Mock
    private Observer<Resource<List<Repository>>> observer;

    private RepoListViewModel viewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        viewModel = new RepoListViewModel(gitHubRepository);
    }

    @Test
    public void searchOrg_emitsLoadingStateInitially() {
        viewModel.getRepos().observeForever(observer);

        viewModel.searchOrg("square");

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.LOADING, result.getStatus());

        viewModel.getRepos().removeObserver(observer);
    }

    @Test
    public void searchOrg_success_postsSuccessState() {
        viewModel.getRepos().observeForever(observer);

        List<Repository> reposList = new ArrayList<>();
        Repository repo = new Repository();
        repo.setName("square-retrofit");
        repo.setDescription("Type-safe HTTP client for Android and Java");
        reposList.add(repo);

        viewModel.searchOrg("square");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<RepoCallback<List<Repository>>> captor = ArgumentCaptor.forClass(RepoCallback.class);
        verify(gitHubRepository).listOrgRepos(eq("square"), captor.capture());

        captor.getValue().onSuccess(reposList);

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.getStatus());
        assertEquals(reposList, result.getData());

        viewModel.getRepos().removeObserver(observer);
    }

    @Test
    public void searchOrg_failure_postsErrorStateWithOrgName() {
        viewModel.getRepos().observeForever(observer);

        viewModel.searchOrg("nonexistent-org");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<RepoCallback<List<Repository>>> captor = ArgumentCaptor.forClass(RepoCallback.class);
        verify(gitHubRepository).listOrgRepos(eq("nonexistent-org"), captor.capture());

        captor.getValue().onError("404 Not Found");

        Resource<List<Repository>> result = viewModel.getRepos().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.getStatus());
        assertEquals("nonexistent-org", result.getMessage());

        viewModel.getRepos().removeObserver(observer);
    }
}
