// Contact Organizer: AngularJS client for the /api REST endpoints.
(function () {
    'use strict';

    angular.module('contactsApp', ['ngRoute'])
        .config(['$routeProvider', function ($routeProvider) {
            $routeProvider
                .when('/', { templateUrl: 'views/list.html', controller: 'ListController', controllerAs: 'vm' })
                .when('/new', { templateUrl: 'views/form.html', controller: 'FormController', controllerAs: 'vm' })
                .when('/contacts/:id/edit', { templateUrl: 'views/form.html', controller: 'FormController', controllerAs: 'vm' })
                .when('/duplicates', { templateUrl: 'views/duplicates.html', controller: 'DuplicatesController', controllerAs: 'vm' })
                .when('/merge/:keepId/:removeId', { templateUrl: 'views/merge.html', controller: 'MergeController', controllerAs: 'vm' })
                .otherwise({ redirectTo: '/' });
        }]);
}());
