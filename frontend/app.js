const taskForm = document.querySelector("#task-form");
const taskTitleInput = document.querySelector("#task-title");
const taskList = document.querySelector("#task-list");
const taskCount = document.querySelector("#task-count");
const emptyState = document.querySelector("#empty-state");

taskForm.addEventListener("submit", (event) => {
  event.preventDefault();

  const title = taskTitleInput.value.trim();
  if (!title) {
    taskTitleInput.focus();
    return;
  }

  const taskItem = document.createElement("li");
  taskItem.className = "task-item";
  taskItem.textContent = title;
  taskList.append(taskItem);

  taskForm.reset();
  taskTitleInput.focus();
  taskCount.textContent = String(taskList.children.length);
  emptyState.hidden = true;
});
