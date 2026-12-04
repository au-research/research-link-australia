'use strict'
const gulp = require('gulp')
const purgecss = require('gulp-purgecss')
const uglifycss = require('gulp-uglifycss')
const watch = require('gulp-watch')
const environments = require('gulp-environments')
const production = environments.production
const browserify = require('browserify')
const babelify = require('babelify')
const source = require('vinyl-source-stream')
const buffer = require('vinyl-buffer')
const sourcemaps = require('gulp-sourcemaps')
const uglify = require('gulp-terser')
const rename = require('gulp-rename')
const size = require('gulp-size')
const sass = require('gulp-sass')(require('sass'));
const autoprefixer = require('gulp-autoprefixer');
const browserSync = require('browser-sync').create();

gulp.task('css', function () {
    const postcss = require('gulp-postcss')

    return gulp.src(['src/main/resources/css/portal.css'])
        .pipe(postcss([
            require('postcss-import'),
            require('autoprefixer'),
        ]))
        .pipe(production(purgecss({
            content: ['src/main/resources/templates/**/*.html'],
            defaultExtractor: content => content.match(/[A-Za-z0-9-_:/]+/g) || []
        })))
        .pipe(production(uglifycss()))
        .pipe(rename('bundle.css'))
        .pipe(size({showFiles:true}))
        .pipe(gulp.dest('src/main/resources/static/css/'))
})

gulp.task('copy-bootstrap-sass', function () {
    return gulp.src('node_modules/bootstrap/scss/**/*.scss').pipe(gulp.dest('src/main/resources/static/sass/bootstrap/'))
})

gulp.task('copy-bootstrap-js', function () {
    return gulp.src('node_modules/bootstrap/dist/js/bootstrap.bundle.min.js').pipe(gulp.dest('src/main/resources/static/js/'))
})

gulp.task('copy-d3-js', function () {
    return gulp.src('node_modules/d3/dist/d3.min.js').pipe(gulp.dest('src/main/resources/static/js/'))
})
gulp.task('copy-template', function () {
    return gulp.src('src/main/resources/templates/**/*.html').pipe(gulp.dest('target/classes/templates/'))
})

gulp.task('copy-static', function () {
    return gulp.src('src/main/resources/static/**/**/*').pipe(gulp.dest('target/classes/static/'))
})

const libs = [
    'tippy.js',
    'jquery',
    'fs'
]

gulp.task('js-libs', function () {
    let b = browserify({
        debug: true
    })

    libs.forEach(function (lib) {
        b.require(lib)
    })

    return b.bundle()
        .pipe(source('vendor.js'))
        .pipe(buffer())
        .pipe(sourcemaps.init())
        .pipe(uglify())
        .pipe(sourcemaps.write('./maps'))
        .pipe(size({showFiles:true}))
        .pipe(gulp.dest('./src/main/resources/static/js/'))
})

gulp.task('js', function () {
    let b = browserify({
        entries: ['./src/main/resources/js/app.js', './src/main/resources/js/portal.js']
    })

    libs.forEach(function (lib) {
        b.external(lib)
    })

    return b
        .transform(babelify.configure({
            presets: ['@babel/preset-env']
        }))
        .bundle()
        .pipe(source('bundle.js'))
        .pipe(buffer())
        .pipe(sourcemaps.init())
        .pipe(production(uglify()))
        .pipe(sourcemaps.write('./maps'))
        .pipe(size({showFiles:true}))
        .pipe(gulp.dest('./src/main/resources/static/js/'))
})

gulp.task('watch', function () {
    watch('src/main/resources/css/**/*.css', gulp.series('css'))
    watch('src/main/resources/js/**/*.js', gulp.series('js'))
    watch('src/main/resources/static/**/*', gulp.series('copy-static'))
    watch('src/main/resources/templates/**/*.html', gulp.series('copy-template'))
})
// Compile Sass and autoprefix
function sassCompile() {
    return gulp
        .src('src/main/resources/static/sass/**/*.scss') // Sass source files
        .pipe(sass().on('error', sass.logError))
        .pipe(autoprefixer())
        .pipe(gulp.dest('target/classes/static/css')) // Output directory
        .pipe(browserSync.stream()); // Inject changes without full page refresh
}

// Watch for changes and run tasks
function sassWatch() {
    gulp.watch('src/main/resources/static/sass/**/*.scss', sassCompile); // Watch Sass files
    gulp.watch('src/main/resources/templates/**/*.html', gulp.series('copy-template'))
}

// Define the default task
gulp.task('sass-watch', gulp.series(sassCompile,sassWatch));
gulp.task('build', gulp.series('copy-bootstrap-sass', 'copy-template', 'css', 'copy-bootstrap-js', 'copy-d3-js', 'js-libs', 'js', 'copy-static'))
