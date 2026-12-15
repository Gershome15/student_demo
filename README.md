# student_demo

<template>
  <div class="hello-container">
    <h1>Hello World! 🎉</h1>
    <p>Congratulations, you have logged in successfully!</p>

    <!-- Action buttons container -->
    <div class="button-container">
      <button @click="goBack" class="btn">Return to login page</button>
      <button @click="openCourseApi" class="btn">Open Course API</button>
      <button @click="fetchCourses" class="btn">Load Courses</button>
      <button @click="goToEnrollment" class="btn">My Enrollments</button>
    </div>

    <div class="container">
      <!-- Improvement 1: show the heading only after Load Courses was clicked -->
      <h2 v-if="hasSearched">Course List</h2>

      <p v-if="loading">Loading...</p>
      <p v-if="statusMessage" class="error-message">{{ statusMessage }}</p>

      <!-- Course Table -->
      <table v-if="courses.length > 0" class="course-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Course Code</th>
            <th>Course Title</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="course in courses" :key="course.id">
            <td>{{ course.id }}</td>
            <td>{{ course.code }}</td>
            <td>{{ course.title }}</td>
          </tr>
        </tbody>
      </table>

      <!-- Empty State -->
      <div v-else-if="hasSearched">
        <p>No courses found in the database.</p>
      </div>

      <!-- Initial State -->
      <div v-else>
        <p>Click the button to load courses.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ref } from 'vue'

const router = useRouter()

// Reactive state variables
const courses = ref([])
const loading = ref(false)
const statusMessage = ref('')
const hasSearched = ref(false)

const goBack = () => {
  localStorage.clear()
  router.push('/')
}

const openCourseApi = () => {
  window.open('http://localhost:8080/api/courses', '_blank')
}

const goToEnrollment = () => {
  router.push('/enrollment')
}

const fetchCourses = async () => {
  loading.value = true
  statusMessage.value = ''

  try {
    const response = await fetch('http://localhost:8080/api/courses')

    if (response.status === 204) {
      courses.value = []
      hasSearched.value = true
      return
    }

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`)
    }

    const data = await response.json()
    courses.value = data
    hasSearched.value = true
  } catch (error) {
    console.error('Error fetching courses:', error)
    statusMessage.value = 'Failed to load courses. Please check if the backend is running.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.hello-container {
  padding: 40px;
  text-align: center;
}

.button-container {
  display: flex;
  gap: 15px;
  justify-content: center;
  padding: 20px 0;
}

.btn {
  padding: 8px 16px;
  cursor: pointer;
}

.container {
  margin: 20px auto;
  max-width: 700px;
}

.error-message {
  color: #d32f2f;
}

/* Improvement 2: nicer table design */
.course-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.course-table th,
.course-table td {
  padding: 12px 15px;
  text-align: left;
}

.course-table th {
  background-color: #2e7d32;
  color: white;
}

.course-table tbody tr {
  border-bottom: 1px solid #ddd;
}

.course-table tbody tr:nth-child(even) {
  background-color: #f5f5f5;
}

.course-table tbody tr:hover {
  background-color: #e8f5e9;
}
</style>