package my.studying.networking.githubclient_v2;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;
import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.ui.repodetails.RepoDetailsViewModel;
import my.studying.networking.githubclient_v2.util.Resource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

public class RepoDetailsViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private GitHubRepository gitHubRepository;

    @Mock
    private Observer<Resource<Repository>> observer;

    private RepoDetailsViewModel viewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        viewModel = new RepoDetailsViewModel(gitHubRepository);
    }

    @Test
    public void loadRepoDetails_emitsLoadingStateInitially() {
        viewModel.getRepoDetails().observeForever(observer);

        viewModel.loadRepoDetails("square", "retrofit");

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.LOADING, result.getStatus());

        viewModel.getRepoDetails().removeObserver(observer);
    }

    @Test
    public void loadRepoDetails_success_postsSuccessState() {
        viewModel.getRepoDetails().observeForever(observer);

        Repository repo = new Repository();
        repo.setName("retrofit");
        repo.setFullName("square/retrofit");
        repo.setDescription("A type-safe HTTP client for Android and Java.");
        repo.setFork(false);
        repo.setForksCount(7000);
        repo.setWatchersCount(40000);
        repo.setOpenIssuesCount(150);

        viewModel.loadRepoDetails("square", "retrofit");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<RepoCallback<Repository>> captor = ArgumentCaptor.forClass(RepoCallback.class);
        verify(gitHubRepository).getRepoDetails(eq("square"), eq("retrofit"), captor.capture());

        captor.getValue().onSuccess(repo);

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.getStatus());
        assertEquals(repo, result.getData());
        assertFalse(result.getData().isFork());

        viewModel.getRepoDetails().removeObserver(observer);
    }

    @Test
    public void loadRepoDetails_forkRepository_forkFlagIsTrue() {
        viewModel.getRepoDetails().observeForever(observer);

        Repository parentRepo = new Repository();
        parentRepo.setFullName("original/retrofit");

        Repository forkRepo = new Repository();
        forkRepo.setName("retrofit-fork");
        forkRepo.setFullName("custom/retrofit-fork");
        forkRepo.setFork(true);
        forkRepo.setParent(parentRepo);

        viewModel.loadRepoDetails("custom", "retrofit-fork");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<RepoCallback<Repository>> captor = ArgumentCaptor.forClass(RepoCallback.class);
        verify(gitHubRepository).getRepoDetails(eq("custom"), eq("retrofit-fork"), captor.capture());

        captor.getValue().onSuccess(forkRepo);

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.getStatus());
        assertTrue(result.getData().isFork());
        assertNotNull(result.getData().getParent());
        assertEquals("original/retrofit", result.getData().getParent().getFullName());

        viewModel.getRepoDetails().removeObserver(observer);
    }

    @Test
    public void loadRepoDetails_failure_postsErrorState() {
        viewModel.getRepoDetails().observeForever(observer);

        viewModel.loadRepoDetails("square", "nonexistent");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<RepoCallback<Repository>> captor = ArgumentCaptor.forClass(RepoCallback.class);
        verify(gitHubRepository).getRepoDetails(eq("square"), eq("nonexistent"), captor.capture());

        captor.getValue().onError("Network Error");

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.getStatus());
        assertEquals("Network Error", result.getMessage());

        viewModel.getRepoDetails().removeObserver(observer);
    }
}
